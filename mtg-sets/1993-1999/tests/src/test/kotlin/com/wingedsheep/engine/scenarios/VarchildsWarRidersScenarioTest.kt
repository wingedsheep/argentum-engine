package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.all.cards.VarchildsWarRiders
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class VarchildsWarRidersScenarioTest : FunSpec({
    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        registerCard(VarchildsWarRiders)
        initMirrorMatch(Deck.of("Mountain" to 40), startingPlayer = 1)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("paying twice grants three Survivor tokens, declining leaves those tokens alone") {
        val d = driver()
        val me = d.player1
        val riders = d.putCreatureOnBattlefield(me, "Varchild's War-Riders")
        for (expected in listOf(1, 3)) {
            d.passPriorityUntil(Step.UPKEEP, me)
            d.bothPass()
            d.submitYesNo(me, true).error shouldBe null
            while (d.pendingDecision != null) d.autoResolveDecision()
            d.getCreatures(d.player2).size shouldBe expected
            d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        d.passPriorityUntil(Step.UPKEEP, me)
        d.bothPass()
        d.submitYesNo(me, false).error shouldBe null
        d.getGraveyard(me).contains(riders) shouldBe true
        d.getCreatures(d.player2).size shouldBe 3
    }
})
