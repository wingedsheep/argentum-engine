package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class JyotiMoagAncientScenarioTest : ScenarioTestBase() {

    init {
        test("land creatures get the combat bonus and ordinary lands do not") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Jyoti, Moag Ancient")
                .withCardOnBattlefield(1, "Dryad Arbor")
                .withCardOnBattlefield(1, "Forest")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            val permanent = game.findPermanent("Dryad Arbor")!!
            game.state.projectedState.getPower(permanent) shouldBe 3
            game.state.projectedState.getToughness(permanent) shouldBe 3
            game.state.projectedState.isCreature(game.findPermanent("Forest")!!) shouldBe false
        }
    }
}
