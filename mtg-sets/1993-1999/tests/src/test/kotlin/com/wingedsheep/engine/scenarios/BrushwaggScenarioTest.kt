package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class BrushwaggScenarioTest : FunSpec({
    test("becoming blocked by two creatures triggers once") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Mountain" to 40))
        val a = d.player1
        val b = d.player2
        val brushwagg = d.putCreatureOnBattlefield(a, "Brushwagg")
        d.removeSummoningSickness(brushwagg)
        val blockers = List(2) { d.putCreatureOnBattlefield(b, "Grizzly Bears") }
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(a, listOf(brushwagg), b)
        d.bothPass()
        d.declareBlockers(b, blockers.associateWith { listOf(brushwagg) }).error shouldBe null
        d.state.stack.size shouldBe 1
        d.bothPass()
        d.state.projectedState.getPower(brushwagg) shouldBe 1
        d.state.projectedState.getToughness(brushwagg) shouldBe 4
    }
})
