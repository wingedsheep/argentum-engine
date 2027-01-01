package com.wingedsheep.gameserver

import com.wingedsheep.gameserver.config.GameProperties
import com.wingedsheep.gameserver.handler.GamePlayHandler
import com.wingedsheep.gameserver.handler.SeatConnections
import com.wingedsheep.gameserver.protocol.ClientMessage
import com.wingedsheep.gameserver.protocol.GameOverReason
import com.wingedsheep.gameserver.protocol.ServerMessage
import com.wingedsheep.gameserver.repository.GameRepository
import com.wingedsheep.gameserver.session.DetachedSocket
import com.wingedsheep.gameserver.session.PlayerIdentity
import com.wingedsheep.gameserver.session.SessionRegistry
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import org.springframework.beans.factory.annotation.Autowired
import java.util.concurrent.TimeUnit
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

    @Autowired
    private lateinit var gameProperties: GameProperties

    @Autowired
    private lateinit var games: GameRepository

    @Autowired
    private lateinit var gamePlayHandler: GamePlayHandler

    /** For getting a table going, which is slow on a cold server under load. Free when it isn't. */
    private val setupTimeout = 30.seconds

    private inline fun <reified T : ServerMessage> TestWebSocketClient.all(): List<T> = messages.filterIsInstance<T>()

    /** The games of the latest list that no tab is showing. */
    private fun TestWebSocketClient.gamesToOpen(): List<ServerMessage.ActiveGame> =
        all<ServerMessage.ActiveGames>().last().games.filter { it.secondsToOpen != null }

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
        val game = eventually(setupTimeout) { host.all<ServerMessage.GameCreated>().last().sessionId }
        opponent.send(ClientMessage.JoinGame(game, greenCreatures))
        for (client in listOf(host, opponent)) {
            eventually(setupTimeout) { (client.latestMulliganDecision() != null) shouldBe true }
            client.send(ClientMessage.KeepHand())
        }
        for (client in listOf(host, opponent)) {
            eventually(setupTimeout) { (client.latestState() != null) shouldBe true }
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

    /** Start a lobby of [gameMode] for [names], each in a browser that tells its tabs apart if [tabs]. */
    private suspend fun startLobby(names: List<String>, gameMode: String, tabs: Boolean): List<TestWebSocketClient> {
        val clients = names.map { name ->
            createClient().apply {
                connect()
                send(ClientMessage.Connect(name, connectionId = "$name-1".takeIf { tabs }))
                eventually(5.seconds) { all<ServerMessage.Connected>().size shouldBe 1 }
            }
        }
        val host = clients.first()
        host.send(ClientMessage.CreateTournamentLobby(
            setCodes = listOf("POR"), format = "PREMADE_DECKS", maxPlayers = 4, gameMode = gameMode,
        ))
        val lobbyId = eventually(setupTimeout) { host.all<ServerMessage.LobbyCreated>().single().lobbyId }
        // One at a time: two joins at once can have their lobby updates arrive in either order.
        clients.drop(1).forEachIndexed { n, client ->
            client.send(ClientMessage.JoinLobby(lobbyId))
            eventually(setupTimeout) { host.all<ServerMessage.LobbyUpdate>().last().players.size shouldBe n + 2 }
        }
        clients.forEach { it.send(ClientMessage.SubmitSealedDeck(deckList = mapOf("Forest" to 40))) }
        clients.forEach { c -> eventually(setupTimeout) { c.all<ServerMessage.DeckSubmitted>().size shouldBe 1 } }
        host.send(ClientMessage.StartTournamentLobby)
        return clients
    }

    /** A bracket for [names] with everyone ready for round 1. Returns the seats of its matches. */
    private suspend fun startBracket(vararg names: String): List<Pair<TestWebSocketClient, ServerMessage.TournamentMatchStarting>> {
        val clients = startLobby(names.toList(), "TOURNAMENT", tabs = true)
        clients.forEach { c -> eventually(setupTimeout) { c.all<ServerMessage.TournamentStarted>().isNotEmpty() shouldBe true } }
        clients.forEach { it.send(ClientMessage.ReadyForNextRound) }
        return eventually(setupTimeout) {
            clients.mapNotNull { c -> c.all<ServerMessage.TournamentMatchStarting>().singleOrNull()?.let { c to it } }
                .also { it.size shouldBe names.size / 2 * 2 }
        }
    }

    /** Alice, Bob and Carol in a Free-for-All pod, past their mulligans. Returns them and the game id. */
    private suspend fun startPod(): Pair<List<TestWebSocketClient>, String> {
        val clients = startLobby(listOf("Alice", "Bob", "Carol"), "FREE_FOR_ALL", tabs = false)
        val host = clients.first()
        clients.forEach { c ->
            eventually(setupTimeout) { (c.latestMulliganDecision() != null) shouldBe true }
            c.send(ClientMessage.KeepHand())
        }
        clients.forEach { c -> eventually(setupTimeout) { (c.latestState() != null) shouldBe true } }
        return clients to host.all<ServerMessage.FreeForAllGameStarting>().single().gameSessionId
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
            eventually(5.seconds) { t.second.all<ServerMessage.GameOver>().single().gameId shouldBe t.secondGame }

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
            // A timer that fired just as the tab opened the game: too late to cancel, but still to lose.
            val fired = registry.disconnectScheduler.schedule({}, 0, TimeUnit.SECONDS)
            alice.awayTimers[t.secondGame] = PlayerIdentity.AwayTimer(fired, System.currentTimeMillis())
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

            // Opening it again brings it back.
            t.first.send(ClientMessage.ViewGame(t.firstGame))
            eventually(5.seconds) { t.bob.all<ServerMessage.OpponentReconnected>().size shouldBe 1 }
            eventually(5.seconds) {
                val reopened = t.first.messages.indexOfLast { it is ServerMessage.GameOpened }
                t.first.messages.drop(reopened).any { it is ServerMessage.StateUpdate } shouldBe true
            }
        }

        test("a game that starts while the player's tab is busy is announced instead of taking the tab over") {
            val t = twoGames()
            val dave = createClient().apply { connectAs("Dave") }
            // Alice's home tab is the one playing Carol.
            t.second.send(ClientMessage.CreateQuickGameLobby())
            val lobbyId = eventually(5.seconds) { t.second.all<ServerMessage.QuickGameLobbyState>().last().lobbyId }
            dave.send(ClientMessage.JoinQuickGameLobby(lobbyId))
            eventually(5.seconds) { dave.all<ServerMessage.QuickGameLobbyState>().last().players.size shouldBe 2 }
            for (client in listOf(t.second, dave)) client.send(ClientMessage.SubmitQuickGameLobbyDeck(deckList = mapOf("Forest" to 40)))
            eventually(5.seconds) {
                t.second.all<ServerMessage.QuickGameLobbyState>().last().players.all { it.deckSelected } shouldBe true
            }
            for (client in listOf(t.second, dave)) client.send(ClientMessage.SetQuickGameLobbyReady(true))

            // Every tab lists it, as the one game that still has to be opened.
            val ready = eventually(10.seconds) { t.second.gamesToOpen().single() }
            ready.opponentNames shouldBe listOf("Dave")
            eventually(5.seconds) { t.first.gamesToOpen().single().gameSessionId shouldBe ready.gameSessionId }
            t.second.all<ServerMessage.GameStarted>().size shouldBe 1
            // The lobby is done on the tab that was in it, with nothing to explain.
            eventually(5.seconds) { t.second.all<ServerMessage.QuickGameLobbyClosed>().single().reason shouldBe null }
            t.carol.all<ServerMessage.OpponentDisconnected>().shouldBeEmpty()

            val tab = openTab(t.token, "tab-3", game = ready.gameSessionId)
            eventually(5.seconds) { (tab.latestMulliganDecision() != null) shouldBe true }
            eventually(5.seconds) { dave.all<ServerMessage.OpponentReconnected>().size shouldBe 1 }
            eventually(5.seconds) { t.second.gamesToOpen().shouldBeEmpty() }

            tab.send(ClientMessage.Concede())
            eventually(5.seconds) {
                t.first.all<ServerMessage.ActiveGames>().last().games.map { it.gameSessionId } shouldBe
                    listOf(t.firstGame, t.secondGame)
            }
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

        test("a tab that says it isn't home leaves the lobby where it is, and still hears about the games") {
            val home = createClient().apply {
                connect()
                send(ClientMessage.Connect("Alice", connectionId = "tab-1"))
                eventually(5.seconds) { all<ServerMessage.Connected>().size shouldBe 1 }
            }
            val token = home.all<ServerMessage.Connected>().single().token
            val other = createClient().apply {
                connect()
                send(ClientMessage.Connect("Alice", token, connectionId = "tab-2", home = false))
                eventually(5.seconds) { all<ServerMessage.ActiveGames>().size shouldBe 1 }
            }
            other.all<ServerMessage.ActiveGames>().single().isHome shouldBe false
            other.all<ServerMessage.GameUnavailable>().shouldBeEmpty()
            home.all<ServerMessage.SessionReplaced>().shouldBeEmpty()
            home.isOpen shouldBe true
        }

        test("a practice game left for a match closes in the tab that had it") {
            val t = twoGames()
            val alice = registry.getIdentityByToken(t.token)!!
            gamePlayHandler.leavePracticeGame(games.findById(t.firstGame)!!, alice.playerId)
            eventually(5.seconds) { t.first.all<ServerMessage.GameUnavailable>().single().gameSessionId shouldBe t.firstGame }
            t.second.all<ServerMessage.GameUnavailable>().shouldBeEmpty()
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

        test("a connection that was replaced can't take the game back from the tab that has it") {
            val t = twoGames()
            val alice = registry.getIdentityByToken(t.token)!!
            val game = games.findById(t.secondGame)!!

            seats.open(DetachedSocket, alice, alice.toPlayerSession(DetachedSocket), game)

            game.getPlayerSession(alice.playerId)!!.isConnected shouldBe true
            t.second.all<ServerMessage.GameOpenedElsewhere>().shouldBeEmpty()
        }

        test("a game two seats end at once is finished once") {
            val t = twoGames()
            val game = games.findById(t.secondGame)!!
            t.second.send(ClientMessage.Concede())
            eventually(5.seconds) { t.carol.all<ServerMessage.GameOver>().size shouldBe 1 }
            gamePlayHandler.handleGameOver(game)
            t.carol.all<ServerMessage.GameOver>().size shouldBe 1
        }

        test("a player out of a pod that plays on is free for another game, which the pod's end leaves alone") {
            val (clients, pod) = startPod()
            val (alice, bob, carol) = clients
            val token = carol.all<ServerMessage.Connected>().single().token
            carol.send(ClientMessage.Concede())
            eventually(5.seconds) { carol.all<ServerMessage.PlayerEliminated>().size shouldBe 1 }
            val refreshed = openTab(token, "tab-2")
            eventually(5.seconds) { refreshed.all<ServerMessage.FreeForAllGameStarting>().size shouldBe 1 }
            val identity = registry.getIdentityByToken(token)!!
            eventually(5.seconds) { seats.gameShownOn(identity.webSocketSession!!, identity) shouldBe null }

            refreshed.send(ClientMessage.LeaveLobby)
            refreshed.send(ClientMessage.CreateGame(greenCreatures))
            val next = eventually(5.seconds) { refreshed.all<ServerMessage.GameCreated>().single().sessionId }
            games.findById(pod)!!.getPlayerSession(identity.playerId)!!.isConnected shouldBe false

            bob.send(ClientMessage.Concede())
            eventually(5.seconds) { alice.all<ServerMessage.GameOver>().size shouldBe 1 }
            registry.getPlayerSession(identity.webSocketSession!!.id)!!.currentGameSessionId shouldBe next
        }

        test("a pod player who comes back after a server restart gets their seat, not a countdown") {
            val (clients, pod) = startPod()
            val token = clients[0].all<ServerMessage.Connected>().single().token
            val identity = registry.getIdentityByToken(token)!!
            clients[0].close()
            eventually(5.seconds) { identity.isConnected shouldBe false }
            // What a restored game looks like: the seat is known, but no session holds it.
            val game = games.findById(pod)!!
            game.getPlayers().forEach { game.removePlayer(it.playerId) }

            val back = openTab(token, "tab-2")
            eventually(5.seconds) { back.all<ServerMessage.FreeForAllGameStarting>().single().gameSessionId shouldBe pod }
            eventually(5.seconds) { identity.awayTimers.isEmpty() shouldBe true }
            game.getPlayerSession(identity.playerId)!!.isConnected shouldBe true
            // The others aren't back yet, but are still known by name.
            game.seatInfos(identity.playerId).map { it.name }.toSet() shouldBe setOf("Alice", "Bob", "Carol")
        }

        test("refreshing a match's tab doesn't bring back the table that was being watched") {
            val (mine, other) = startBracket("Alice", "Bob", "Carol", "Dave").groupBy { it.second.gameSessionId }.values.toList()
            val (home, match) = mine.first()
            val watched = other.first().second.gameSessionId
            for ((client, _) in other) {
                client.send(ClientMessage.ViewGame(watched))
                eventually(5.seconds) { (client.latestMulliganDecision() != null) shouldBe true }
            }
            home.send(ClientMessage.SpectateGame(watched))
            eventually(5.seconds) { home.all<ServerMessage.SpectatingStarted>().size shouldBe 1 }

            val token = home.all<ServerMessage.Connected>().single().token
            val identity = registry.getIdentityByToken(token)!!
            val homeSocket = identity.webSocketSession!!.id
            openTab(token, "match", match.gameSessionId)
            home.close()
            eventually(5.seconds) { registry.getPlayerSession(homeSocket) shouldBe null }

            // With no other tab left the refreshed one is the home tab too, but it shows the match.
            val refreshed = openTab(token, "match", match.gameSessionId)
            eventually(5.seconds) { (refreshed.latestMulliganDecision() != null) shouldBe true }
            refreshed.all<ServerMessage.SpectatingStarted>().shouldBeEmpty()
            identity.currentSpectatingGameId shouldBe null
        }

        test("a tournament match waits on the standings until each player opens it") {
            val (first, second) = startBracket("Alice", "Bob", "Carol")
            val (client, match) = first
            match.opened shouldBe false
            val waiting = eventually(5.seconds) { client.gamesToOpen().single() }
            waiting.gameSessionId shouldBe match.gameSessionId
            waiting.lobbyId shouldBe match.lobbyId
            client.all<ServerMessage.GameStarted>().shouldBeEmpty()

            // The home tab still gets the standings after a reload, and still isn't put in the match.
            val token = client.all<ServerMessage.Connected>().single().token
            val reloaded = openTab(token, "reloaded")
            eventually(5.seconds) { reloaded.all<ServerMessage.TournamentMatchStarting>().single().opened shouldBe false }
            reloaded.all<ServerMessage.GameOpened>().shouldBeEmpty()
            eventually(5.seconds) { reloaded.all<ServerMessage.ActiveMatches>().isNotEmpty() shouldBe true }

            for (seat in listOf(reloaded, second.first)) {
                seat.send(ClientMessage.ViewGame(match.gameSessionId))
                eventually(5.seconds) { (seat.latestMulliganDecision() != null) shouldBe true }
            }
            eventually(5.seconds) { reloaded.gamesToOpen().shouldBeEmpty() }

            // The start of the game reaches the tab that opens it first, and isn't repeated.
            reloaded.all<ServerMessage.GameStarted>().size shouldBe 1
            reloaded.send(ClientMessage.ViewGame(match.gameSessionId))
            eventually(5.seconds) { reloaded.all<ServerMessage.GameOpened>().size shouldBe 2 }
            eventually(5.seconds) { reloaded.all<ServerMessage.MulliganDecision>().size shouldBe 2 }
            reloaded.all<ServerMessage.GameStarted>().size shouldBe 1
            second.first.send(ClientMessage.Concede())
            eventually(5.seconds) { reloaded.all<ServerMessage.MatchComplete>().isNotEmpty() shouldBe true }
        }

        test("a match between the only two players opens right away") {
            for ((client, match) in startBracket("Alice", "Bob")) {
                match.opened shouldBe true
                eventually(5.seconds) { (client.latestMulliganDecision() != null) shouldBe true }
            }
        }

        test("a player at the game limit can't start or join another until one ends") {
            val limit = gameProperties.maxGamesPerPlayer
            val alice = createClient().apply { connectAs("Alice") }
            repeat(limit) { n ->
                alice.send(ClientMessage.CreateGame(greenCreatures))
                eventually(5.seconds) { alice.all<ServerMessage.GameCreated>().size shouldBe n + 1 }
            }
            val bob = createClient().apply { connectAs("Bob") }
            bob.send(ClientMessage.CreateGame(greenCreatures))
            val bobsGame = eventually(5.seconds) { bob.all<ServerMessage.GameCreated>().single().sessionId }

            alice.send(ClientMessage.CreateGame(greenCreatures))
            alice.send(ClientMessage.JoinGame(bobsGame, greenCreatures))
            alice.send(ClientMessage.CreateQuickGameLobby(vsAi = false))
            eventually(5.seconds) { alice.all<ServerMessage.Error>().count { "unfinished" in it.message } shouldBe 3 }
            alice.all<ServerMessage.GameCreated>().size shouldBe limit

            alice.send(ClientMessage.CancelGame)
            alice.send(ClientMessage.JoinGame(bobsGame, greenCreatures))
            eventually(5.seconds) { (bob.latestMulliganDecision() != null) shouldBe true }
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
