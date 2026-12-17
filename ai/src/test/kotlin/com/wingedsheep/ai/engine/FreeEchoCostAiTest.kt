package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.MoggWarMarshal
import com.wingedsheep.mtg.sets.definitions.tsp.cards.ThickSkinnedGoblin
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Thick-Skinned Goblin's `FreeKeywordCosts(ECHO)` turns an echo payment into "Pay {1}{R}" / "Pay {0}"
 * / "Sacrifice it". Picking the printed cost only selects it — the mana is asked for next — so it
 * simulates to the same board as {0}, and the tie used to fall to the first, dearer option. The AI
 * pays {0} and keeps its lands.
 */
class FreeEchoCostAiTest : FunSpec({

    test("with Thick-Skinned Goblin out, the AI pays {0} for Mogg War Marshal's echo") {
        val d = GameTestDriver().apply {
            registerCards(TestCards.all + listOf(ThickSkinnedGoblin, MoggWarMarshal))
            initMirrorMatch(Deck.of("Mountain" to 40), skipMulligans = true)
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        val me = d.activePlayer!!
        d.putPermanentOnBattlefield(me, ThickSkinnedGoblin.name)
        val marshal = d.putPermanentOnBattlefield(me, MoggWarMarshal.name)
        repeat(2) { d.putLandOnBattlefield(me, "Mountain") }
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.getOpponent(me))
        d.passPriorityUntil(Step.UPKEEP, me)
        while (d.pendingDecision == null && d.stackSize > 0) d.passPriority(d.state.priorityPlayerId!!)

        val simulator = GameSimulator(d.cardRegistry)
        val responder = DecisionResponder(simulator, AIPlayer.defaultEvaluator())
        simulator.decisionResolver = { state, next -> responder.respond(state, next, next.playerId) }

        val ask = d.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        val chosen = responder.respond(d.state, ask, me).shouldBeInstanceOf<OptionChosenResponse>()
        ask.options[chosen.optionIndex] shouldBe "Pay {0}"
        d.submitDecision(me, chosen).error shouldBe null
        (marshal in d.state.getBattlefield()) shouldBe true
        d.getUntappedLands(me).size shouldBe 2
    }
})
