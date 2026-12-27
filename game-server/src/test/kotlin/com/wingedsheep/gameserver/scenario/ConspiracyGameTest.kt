package com.wingedsheep.gameserver.scenario

import com.wingedsheep.engine.core.CardsRevealedEvent
import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.view.ClientStateTransformer
import com.wingedsheep.mtg.sets.MtgSetCatalog
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CardEntry
import com.wingedsheep.sdk.model.ConspiracyChoice
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.DraftNotes
import com.wingedsheep.sdk.model.DraftSetup
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/** What each player is shown of face-down conspiracies and of cards set aside during the draft. */
class ConspiracyGameTest : FunSpec({
    val pool by lazy {
        val names = setOf("Immediate Action", "Grizzly Bears", "Llanowar Elves", "Divination", "Arcane Savant")
        MtgSetCatalog.all.flatMap { it.cards }.filter { it.name in names }
    }

    test("CR 702.106 — only the owner can see or turn up a hidden agenda") {
        GameTestDriver().run {
            registerCards(pool)
            val deck = Deck(List(40) { "Grizzly Bears" })
            val agenda = ConspiracyChoice("Immediate Action", listOf("Grizzly Bears"))
            initGame(deck, deck, draftSetup = DraftSetup(listOf(agenda)))
            passPriorityUntil(Step.PRECOMBAT_MAIN)
            val id = state.getZone(player1, Zone.COMMAND).single()
            val view = ClientStateTransformer(cardRegistry, predicateEvaluator = services.predicateEvaluator)
            val own = view.transform(state, player1).cards.getValue(id)
            own.chosenCardName shouldBe "Grizzly Bears"
            own.power shouldBe null
            val hidden = view.transform(state, player2).cards.getValue(id)
            hidden.chosenCardName shouldBe null
            hidden.isFaceDown shouldBe true
            hidden.imageUri shouldBe null
            hidden.typeLine shouldBe "Conspiracy"
            hidden.power shouldBe null
            hidden.basePower shouldBe null
            view.transform(state, player1, isSpectator = true).cards.getValue(id).chosenCardName shouldBe null
            legalActions(player1).any { it.action == TurnFaceUp(player1, id) } shouldBe true
            submitExpectFailure(TurnFaceUp(player2, id))
            submitSuccess(TurnFaceUp(player1, id))
            view.transform(state, player2).cards.getValue(id).chosenCardName shouldBe "Grizzly Bears"
        }
    }

    test("Pregame exiles reveal their source without leaking a face-down removal or library identity") {
        GameTestDriver().run {
            registerCards(pool)
            val deck = Deck(
                cards = List(39) { "Grizzly Bears" } + "Arcane Savant",
                sideboard = listOf(CardEntry("Divination"))
            )
            val setup = DraftSetup(
                exiled = mapOf(DraftAbility.ARCANE_SAVANT to listOf("Divination")),
                notes = DraftNotes(removed = mapOf(DraftAbility.COGWORK_GRINDER to listOf("Llanowar Elves")))
            )
            initGame(deck, deck, draftSetup = setup)
            val announcement = events.filterIsInstance<CardsRevealedEvent>().single()
            announcement.cardNames shouldBe listOf("Arcane Savant")
            announcement.cardIds.size shouldBe 0
            val view = ClientStateTransformer(cardRegistry, predicateEvaluator = services.predicateEvaluator)
            val public = view.transform(state, player2)
            val notes = public.players.single { it.playerId == player1 }.draftNotes.joinToString()
            notes.contains("Arcane Savant") shouldBe true
            notes.contains("Llanowar Elves") shouldBe false
            notes.contains("1 removed face down") shouldBe true
            public.cards.getValue(state.getZone(player1, Zone.EXILE).single()).name shouldBe "Divination"
        }
    }
})
