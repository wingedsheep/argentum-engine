package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.MoggWarMarshal
import com.wingedsheep.mtg.sets.definitions.tsp.cards.ThickSkinnedGoblin
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Thick-Skinned Goblin (TSP #182) — "You may pay {0} rather than pay the echo cost for permanents
 * you control." Mogg War Marshal's Echo {1}{R} comes due with two Mountains up: the Goblin offers
 * {0} beside it, and paying {0} keeps the Marshal without tapping a land.
 */
class ThickSkinnedGoblinScenarioTest : FunSpec({

    test("Mogg War Marshal's echo is paid with {0}, lands left untapped") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(ThickSkinnedGoblin, MoggWarMarshal))
        d.initMirrorMatch(deck = Deck.of("Mountain" to 40))
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = d.activePlayer!!
        d.putPermanentOnBattlefield(me, "Thick-Skinned Goblin")
        val marshal = d.putPermanentOnBattlefield(me, "Mogg War Marshal")
        repeat(2) { d.putLandOnBattlefield(me, "Mountain") }
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.getOpponent(me))
        d.passPriorityUntil(Step.UPKEEP, me)
        while (d.pendingDecision == null && d.stackSize > 0) d.passPriority(d.state.priorityPlayerId!!)

        val ask = d.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        ask.options shouldBe listOf("Pay {1}{R}", "Pay {0}", "Sacrifice Mogg War Marshal")
        d.submitDecision(me, OptionChosenResponse(ask.id, 1))

        withClue("kept for free") {
            (marshal in d.state.getBattlefield()) shouldBe true
            d.getUntappedLands(me).size shouldBe 2
        }
    }
})
