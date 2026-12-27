package com.wingedsheep.gameserver.lobby

import com.wingedsheep.engine.limited.BoosterGenerator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.gameserver.handler.ConnectionHandler.Companion.cardToSealedCardInfo
import com.wingedsheep.gameserver.persistence.restoreTournamentLobby
import com.wingedsheep.gameserver.persistence.toPersistent
import com.wingedsheep.gameserver.session.PlayerIdentity
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.*
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class ConspiracyDeckTest : FunSpec({
    val host = EntityId("host")
    val kind = DraftAbility.CALLER_OF_THE_UNTAMED
    val agenda = card("Agenda") {
        typeLine = "Conspiracy"
        conspiracy = Conspiracy(hiddenNames = 2, deckReduction = 5)
    }
    val maker = card("Maker") {
        typeLine = "Artifact"
        manaCost = "{1}"
        draftAbility = kind
    }
    val body = card("Body") {
        typeLine = "Creature — Bear"
        manaCost = "{2}"
        power = 2
        toughness = 2
    }
    val pool = listOf(agenda, maker, body)
    val deck = mapOf("Maker" to 1, "Forest" to 34)
    val choices = DraftSelections(
        listOf(ConspiracyChoice("Agenda", listOf("Maker", "Body"))),
        mapOf(kind to listOf("Body"))
    )
    val notes = DraftNotes(numbers = mapOf(DraftAbility.GARBAGE_FIRE to 4))
    fun lobby() = TournamentLobby(
        setCodes = listOf("TST"), setNames = listOf("Test"),
        boosterGenerator = BoosterGenerator(emptyMap()), format = TournamentFormat.DRAFT
    ).apply {
        addPlayer(PlayerIdentity(playerId = host, playerName = "Host"))
        players[host] = players.getValue(host).copy(cardPool = pool, draftNotes = notes)
        restoreFromPersistence(LobbyState.DECK_BUILDING, hostPlayerId = host)
    }

    test("a split card contributes two individual agenda names under CR 201.4b") {
        val split = card("Left // Right") {
            layout = CardLayout.SPLIT
            face("Left") {
                manaCost = "{1}"
                typeLine = "Instant"
            }
            face("Right") {
                manaCost = "{2}"
                typeLine = "Sorcery"
            }
        }
        val registry = CardRegistry().apply { register(listOf(split)) }
        fun names(vararg names: String) = DraftSelections(listOf(ConspiracyChoice("Agenda", names.toList())))
        names("Left", "Right").nameError(registry) shouldBe null
        names("Right", "Left // Right").nameError(registry) shouldBe
            "Agenda: \"Left // Right\" is not the name of a Magic card"
    }

    test("the lobby derives deck size, sideboard, and whole-pool status separately per game") {
        val lobby = lobby()
        lobby.submitDeck(host, deck).shouldBeInstanceOf<TournamentLobby.DeckSubmissionResult.Error>()
        lobby.submitDeck(host, deck, draftSelections = choices).shouldBeInstanceOf<TournamentLobby.DeckSubmissionResult.Success>()
        lobby.sideboardFor(host, deck)["Agenda"] shouldBe null
        lobby.sideboardFor(host, deck)["Body"] shouldBe 1
        lobby.draftSetupFor(host, deck) shouldBe DraftSetup(choices.conspiracies, choices.exiled, notes, false)
        val next = deck + ("Body" to 1)
        val changed = choices.copy(exiled = emptyMap())
        lobby.matchDeckError(host, next, changed) shouldBe null
        lobby.players.getValue(host).matchDraftSelections = changed
        val restored = restoreTournamentLobby(
            lobby.toPersistent(), CardRegistry().apply { register(pool) }, BoosterGenerator(emptyMap())
        ).first
        restored.draftSetupFor(host, next) shouldBe DraftSetup(changed.conspiracies, emptyMap(), notes, true)
    }

    test("a conspiracy left unselected isn't part of the game's sideboard") {
        val lobby = lobby()
        val list = deck + ("Forest" to 39)
        lobby.submitDeck(host, list).shouldBeInstanceOf<TournamentLobby.DeckSubmissionResult.Success>()
        lobby.sideboardFor(host, list)["Agenda"] shouldBe null
        lobby.sideboardFor(host, list)["Body"] shouldBe 1
    }

    test("a selected conspiracy shrinks whatever minimum deck size the format has") {
        choices.deckMinimum(pool) shouldBe 35
        choices.deckMinimum(pool, base = 60) shouldBe 55
    }

    test("the pool card says which draft abilities may exile it") {
        val abilities = cardToSealedCardInfo(body).pregameExile
        abilities shouldBe listOf(DraftAbility.VOLATILE_CHIMERA.name, DraftAbility.CALLER_OF_THE_UNTAMED.name)
        cardToSealedCardInfo(maker).pregameExile.size shouldBe 0
    }

    test("every selected copy must exist, be eligible, and have distinct agenda names") {
        val illegal = listOf(
            choices.copy(conspiracies = choices.conspiracies + choices.conspiracies),
            choices.copy(conspiracies = listOf(ConspiracyChoice("Agenda", listOf("Maker", "Maker")))),
            choices.copy(exiled = mapOf(kind to listOf("Body", "Body"))),
            choices.copy(exiled = mapOf(DraftAbility.ARCANE_SAVANT to listOf("Body"))),
        )
        for (selection in illegal) {
            lobby().submitDeck(host, deck, draftSelections = selection).shouldBeInstanceOf<TournamentLobby.DeckSubmissionResult.Error>()
        }
        for (name in listOf("Agenda", "Body")) {
            lobby().submitDeck(host, deck + (name to 1), draftSelections = choices)
                .shouldBeInstanceOf<TournamentLobby.DeckSubmissionResult.Error>()
        }
    }

    test("bots put useful agendas in the command zone and reserve a copyable sideboard creature") {
        val list = deck + ("Forest" to 39)
        val setup = DraftSelections.forBot(pool + body, list + ("Body" to 1))
        setup.exiled shouldBe choices.exiled
        setup.conspiracies.single().names.toSet() shouldBe setOf("Maker", "Body")
    }
})
