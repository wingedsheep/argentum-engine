package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MassOfMysteriesScenarioTest : ScenarioTestBase() {

    init {
        test("grants myriad to another Elemental when combat begins") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Mass of Mysteries")
                .withCardOnBattlefield(1, "Air Elemental")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val elemental = game.findPermanent("Air Elemental")!!
            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            if (game.state.pendingDecision is ChooseTargetsDecision) game.selectTargets(listOf(elemental)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(elemental, Keyword.MYRIAD) shouldBe true
            game.state.projectedState.hasKeyword(game.findPermanent("Mass of Mysteries")!!, Keyword.MYRIAD) shouldBe false
        }
    }
}
