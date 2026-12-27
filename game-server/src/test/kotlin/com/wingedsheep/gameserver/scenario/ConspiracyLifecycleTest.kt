package com.wingedsheep.gameserver.scenario

import com.wingedsheep.engine.core.CardsRevealedEvent
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.Concede
import com.wingedsheep.engine.core.GameRestartRequest
import com.wingedsheep.engine.core.GameRestarter
import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.legalactions.MeaningfulActionFilter
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.mtg.sets.MtgSetCatalog
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.ConspiracyChoice
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.DraftSetup
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ConspiracyLifecycleTest : FunSpec({
    val agenda = ConspiracyChoice("Immediate Action", listOf("Mistcutter Hydra"))
    val cards by lazy {
        val names = setOf(
            "Island", "Mistcutter Hydra", "Immediate Action", "Emissary's Ploy",
            "Grizzly Bears", "Giant Growth", "Echoing Boon",
        )
        MtgSetCatalog.all.flatMap { it.cards + it.basicLands }.filter { it.name in names }
    }
    fun game(choice: ConspiracyChoice, start: Int = 0) = GameTestDriver().apply {
        registerCards(cards)
        val deck = Deck(List(40) { "Mistcutter Hydra" })
        initGame(deck, deck, startingPlayer = start, draftSetup = DraftSetup(listOf(choice)))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("Emissary's Ploy prices the announced X rather than the X printed in hand") {
        game(ConspiracyChoice("Emissary's Ploy", manaValue = 3)).run {
            repeat(3) { putLandOnBattlefield(player1, "Island") }
            val hydra = getHand(player1).first()
            submitExpectFailure(CastSpell(player1, hydra, xValue = 1))
            submitSuccess(CastSpell(player1, hydra, xValue = 2))
        }
    }

    test("Echoing Boon rechecks the spell's live targets when the trigger resolves") {
        game(ConspiracyChoice("Echoing Boon", listOf("Grizzly Bears"))).run {
            val bears = putCreatureOnBattlefield(player1, "Grizzly Bears")
            submitSuccess(TurnFaceUp(player1, state.getZone(player1, Zone.COMMAND).single()))
            giveMana(player1, Color.GREEN)
            castSpell(player1, putCardInHand(player1, "Giant Growth"), listOf(bears)).error shouldBe null
            state.stack.size shouldBe 2
            moveToGraveyard(bears)
            bothPass().pendingDecision shouldBe null
            state.stack.size shouldBe 1
        }
    }

    test("A face-up special action is a response on an opponent's turn") {
        game(agenda, start = 1).run {
            passPriority(player2)
            val responses = legalActions(player1).filter { it.action is TurnFaceUp }
            responses.size shouldBe 1
            MeaningfulActionFilter.shouldAutoPass(state, player1, responses) shouldBe false
        }
    }

    test("CR 702.106e reveals the agenda at departure and at game end without repeating it") {
        for (ownerConcedes in listOf(true, false)) game(agenda).run {
            val id = state.getZone(player1, Zone.COMMAND).single()
            val events = submitSuccess(Concede(if (ownerConcedes) player1 else player2)).events
            events.filterIsInstance<CardsRevealedEvent>().single { id in it.cardIds }.cardNames shouldBe listOf(agenda.card)
        }
    }

    test("A restart returns a revealed agenda face down to the command zone instead of the library") {
        game(agenda).run {
            val original = state.getZone(player1, Zone.COMMAND).single()
            submitSuccess(TurnFaceUp(player1, original))
            val next = GameRestarter(cardRegistry).restart(state, GameRestartRequest(player1)).state
            val fresh = next.getZone(player1, Zone.COMMAND).single()
            (fresh != original) shouldBe true
            next.getEntity(fresh)?.has<FaceDownComponent>() shouldBe true
            next.getZone(player1, Zone.LIBRARY).size shouldBe 33
        }
    }
})
