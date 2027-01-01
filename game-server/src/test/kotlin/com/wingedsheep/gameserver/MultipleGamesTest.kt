package com.wingedsheep.gameserver

import com.wingedsheep.gameserver.handler.SeatConnections
import com.wingedsheep.gameserver.protocol.ClientMessage
import com.wingedsheep.gameserver.protocol.GameOverReason
import com.wingedsheep.gameserver.protocol.ServerMessage
import com.wingedsheep.gameserver.session.SessionRegistry
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import org.springframework.beans.factory.annotation.Autowired
import kotlin.time.Duration.Companion.seconds

/**
 * One player in several games at once, each in its own browser tab: the tabs don't evict each other,
 * and everything that happens to one game — an action, its end, its tab closing — leaves the rest alone.
 */
class MultipleGamesTest : GameServerTestBase() {

    @Autowired
    private lateinit var registry: SessionRegistry

    @Autowired
    private lateinit var seats: SeatConnections

    private inline fun <reified T : ServerMessage> TestWebSocketClient.all(): List<T> = messages.filterIsInstance<T>()

    /** Open another tab for the player behind [token]. */
    private suspend fun openTab(token: String, tab: String, game: String? = null): TestWebSocketClient =
        createClient().apply {
            connect()
            send(ClientMessage.Connect("Alice", token, connectionId = tab, gameSessionId = game))
            eventually(5.seconds) { all<ServerMessage.Reconnected>().size shouldBe 1 }
        }

    /** [host] creates a game and a fresh opponent joins it; both keep. Returns the game id and the opponent. */
    private suspend fun playAgainst(host: TestWebSocketClient, opponentName: String): Pair<String, TestWebSocketClient> {
        val opponent = createClient().apply { connectAs(opponentName) }
        host.send(ClientMessage.CreateGame(greenCreatures))
        val game = eventually(5.seconds) { host.all<ServerMessage.GameCreated>().last().sessionId }
        opponent.send(ClientMessage.JoinGame(game, greenCreatures))
        for (client in listOf(host, opponent)) {
            eventually(5.seconds) { (client.latestMulliganDecision() != null) shouldBe true }
            client.send(ClientMessage.KeepHand())
        }
        for (client in listOf(host, opponent)) {
            eventually(5.seconds) { (client.latestState() != null) shouldBe true }
        }
        return game to opponent
    }

    private class TwoGames(
        val token: String,
        val first: TestWebSocketClient,
        val firstGame: String,
        val bob: TestWebSocketClient,
        val second: TestWebSocketClient,
        val secondGame: String,
        val carol: TestWebSocketClient,
    )

    /** Alice plays Bob in one tab, then opens a second tab and plays Carol there. */
    private suspend fun twoGames(): TwoGames {
        val first = createClient().apply {
            connect()
            send(ClientMessage.Connect("Alice", connectionId = "tab-1"))
            eventually(5.seconds) { all<ServerMessage.Connected>().size shouldBe 1 }
        }
        val token = first.all<ServerMessage.Connected>().single().token
        val (firstGame, bob) = playAgainst(first, "Bob")
        val second = openTab(token, "tab-2")
        val (secondGame, carol) = playAgainst(second, "Carol")
        return TwoGames(token, first, firstGame, bob, second, secondGame, carol)
    }

    init {
        test("a second tab leaves the first one's game open, and each tab plays its own game") {
            val t = twoGames()

            t.first.isOpen shouldBe true
            t.first.all<ServerMessage.SessionReplaced>().shouldBeEmpty()
            t.bob.all<ServerMessage.OpponentDisconnected>().shouldBeEmpty()

            val firstUpdates = t.first.stateUpdateCount()
            t.second.send(ClientMessage.Concede())
            eventually(5.seconds) { t.carol.all<ServerMessage.GameOver>().size shouldBe 1 }
            t.second.all<ServerMessage.GameOver>().single().gameId shouldBe t.secondGame

            // The other game saw nothing of it, and still takes actions.
            t.first.all<ServerMessage.GameOver>().shouldBeEmpty()
            t.first.stateUpdateCount() shouldBe firstUpdates
            t.first.send(ClientMessage.Concede())
            eventually(5.seconds) { t.bob.all<ServerMessage.GameOver>().single().gameId shouldBe t.firstGame }
        }

        test("closing one game's tab only counts down that game, and reopening it stops the count") {
            val t = twoGames()

            t.second.close()
            eventually(5.seconds) { t.carol.all<ServerMessage.OpponentDisconnected>().size shouldBe 1 }
            t.bob.all<ServerMessage.OpponentDisconnected>().shouldBeEmpty()

            val reopened = openTab(t.token, "tab-3", game = t.secondGame)
            reopened.all<ServerMessage.Reconnected>().single().contextId shouldBe t.secondGame
            eventually(5.seconds) { (reopened.latestState() != null) shouldBe true }
            eventually(5.seconds) { t.carol.all<ServerMessage.OpponentReconnected>().size shouldBe 1 }
            t.first.isOpen shouldBe true
        }

        test("an away game is conceded when its time runs out, while the other one goes on") {
            val t = twoGames()
            val alice = registry.getIdentityByToken(t.token)!!
            t.second.close()
            eventually(5.seconds) { alice.awayTimers.keys.toList() shouldBe listOf(t.secondGame) }

            seats.onAwayTimeout(alice, t.secondGame)

            eventually(5.seconds) {
                t.carol.all<ServerMessage.GameOver>().single().reason shouldBe GameOverReason.DISCONNECTION
            }
            alice.gameSessionIds shouldBe listOf(t.firstGame)
            t.first.all<ServerMessage.GameOver>().shouldBeEmpty()
        }

        test("the away timer does nothing once a tab has the game open again") {
            val t = twoGames()
            val alice = registry.getIdentityByToken(t.token)!!
            seats.onAwayTimeout(alice, t.secondGame)
            t.carol.all<ServerMessage.GameOver>().shouldBeEmpty()
            alice.gameSessionIds shouldBe listOf(t.firstGame, t.secondGame)
        }

        test("refreshing a game's tab picks the same game back up without ever showing the player as gone") {
            val t = twoGames()
            val refreshed = openTab(t.token, "tab-2", game = t.secondGame)

            eventually(5.seconds) { (refreshed.latestState() != null) shouldBe true }
            eventually(5.seconds) { t.second.isOpen shouldBe false }
            t.carol.all<ServerMessage.OpponentDisconnected>().shouldBeEmpty()
            registry.getIdentityByToken(t.token)!!.awayTimers.isEmpty() shouldBe true
            refreshed.send(ClientMessage.Concede())
            eventually(5.seconds) { t.carol.all<ServerMessage.GameOver>().size shouldBe 1 }
        }

        test("opening a game that another tab shows moves it there") {
            val t = twoGames()
            val third = openTab(t.token, "tab-3", game = t.firstGame)

            eventually(5.seconds) {
                t.first.all<ServerMessage.GameOpenedElsewhere>().single().gameSessionId shouldBe t.firstGame
            }
            t.first.isOpen shouldBe true
            t.bob.all<ServerMessage.OpponentDisconnected>().shouldBeEmpty()

            // The tab that gave it up can't act in it any more, and can take it back.
            t.first.send(ClientMessage.Concede())
            eventually(5.seconds) { t.first.allErrors().size shouldBe 1 }
            t.bob.all<ServerMessage.GameOver>().shouldBeEmpty()
            t.first.send(ClientMessage.ViewGame(t.firstGame))
            eventually(5.seconds) {
                third.all<ServerMessage.GameOpenedElsewhere>().single().gameSessionId shouldBe t.firstGame
            }
        }

        test("switching a tab to another game puts the one it was showing away") {
            val t = twoGames()
            t.first.send(ClientMessage.ViewGame(t.secondGame))

            eventually(5.seconds) { t.first.all<ServerMessage.GameOpened>().single().gameSessionId shouldBe t.secondGame }
            eventually(5.seconds) { t.bob.all<ServerMessage.OpponentDisconnected>().size shouldBe 1 }
            t.carol.all<ServerMessage.OpponentDisconnected>().shouldBeEmpty()

            // Bob's game no longer reaches this tab; opening it again brings it back.
            val updates = t.first.stateUpdateCount()
            t.first.send(ClientMessage.ViewGame(t.firstGame))
            eventually(5.seconds) { t.bob.all<ServerMessage.OpponentReconnected>().size shouldBe 1 }
            eventually(5.seconds) { (t.first.stateUpdateCount() > updates) shouldBe true }
        }

        test("a game that starts while the player's tab is busy is announced instead of taking the tab over") {
            val t = twoGames()
            val dave = createClient().apply { connectAs("Dave") }
            // Alice's home tab is the one playing Carol.
            t.second.send(ClientMessage.CreateQuickGameLobby())
            val lobbyId = eventually(5.seconds) { t.second.all<ServerMessage.QuickGameLobbyState>().last().lobbyId }
            dave.send(ClientMessage.JoinQuickGameLobby(lobbyId))
            eventually(5.seconds) { dave.all<ServerMessage.QuickGameLobbyState>().last().players.size shouldBe 2 }
            for (client in listOf(t.second, dave)) client.send(ClientMessage.SubmitQuickGameLobbyDeck(deckList = greenCreatures))
            eventually(5.seconds) {
                t.second.all<ServerMessage.QuickGameLobbyState>().last().players.all { it.deckSelected } shouldBe true
            }
            for (client in listOf(t.second, dave)) client.send(ClientMessage.SetQuickGameLobbyReady(true))

            val ready = eventually(10.seconds) { t.second.all<ServerMessage.GameReady>().single() }
            ready.opponentNames shouldContain "Dave"
            // Every tab can open it.
            eventually(5.seconds) { t.first.all<ServerMessage.GameReady>().single().gameSessionId shouldBe ready.gameSessionId }
            t.second.all<ServerMessage.GameStarted>().size shouldBe 1
            t.carol.all<ServerMessage.OpponentDisconnected>().shouldBeEmpty()

            val tab = openTab(t.token, "tab-3", game = ready.gameSessionId)
            eventually(5.seconds) { (tab.latestMulliganDecision() != null) shouldBe true }
            eventually(5.seconds) { dave.all<ServerMessage.OpponentReconnected>().size shouldBe 1 }
        }

        test("a second home tab takes over from an idle one, and lists no game as its own") {
            val first = createClient().apply {
                connect()
                send(ClientMessage.Connect("Alice", connectionId = "tab-1"))
                eventually(5.seconds) { all<ServerMessage.Connected>().size shouldBe 1 }
            }
            val token = first.all<ServerMessage.Connected>().single().token
            val second = openTab(token, "tab-2")
            eventually(5.seconds) { first.all<ServerMessage.SessionReplaced>().size shouldBe 1 }
            second.all<ServerMessage.Reconnected>().single().context shouldBe null
        }

        test("a game tab can become the home tab") {
            val t = twoGames()
            t.first.send(ClientMessage.ViewHome)
            eventually(5.seconds) { t.first.all<ServerMessage.Reconnected>().size shouldBe 1 }
            // The tab it took over from is playing Carol, so it stays.
            t.second.isOpen shouldBe true
            t.second.all<ServerMessage.SessionReplaced>().shouldBeEmpty()
            t.bob.all<ServerMessage.OpponentDisconnected>().shouldBeEmpty()
        }

        test("a game the player has no seat in is unavailable, and asking for it disturbs nothing") {
            val t = twoGames()
            t.bob.send(ClientMessage.ViewGame(t.secondGame))
            eventually(5.seconds) { t.bob.all<ServerMessage.GameUnavailable>().single().gameSessionId shouldBe t.secondGame }
            val stray = openTab(t.token, "tab-3", game = "no-such-game")
            eventually(5.seconds) { stray.all<ServerMessage.GameUnavailable>().size shouldBe 1 }
            t.first.isOpen shouldBe true
            t.second.isOpen shouldBe true
        }

        test("a client that names no tab still resumes its current game on one connection") {
            val (host, token) = createClient().let {
                it.connectAs("Alice")
                it to it.all<ServerMessage.Connected>().single().token
            }
            val (game, _) = playAgainst(host, "Bob")
            val again = createClient().apply {
                connect()
                send(ClientMessage.Connect("Alice", token))
            }
            eventually(5.seconds) { again.all<ServerMessage.Reconnected>().single().contextId shouldBe game }
            eventually(5.seconds) { (again.latestState() != null) shouldBe true }
            eventually(5.seconds) { host.all<ServerMessage.SessionReplaced>().size shouldBe 1 }
        }
    }
}
