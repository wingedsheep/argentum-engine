package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MaraxusOfKeldScenarioTest : ScenarioTestBase() {
    init {
        test("one untapped artifact creature counts once and tapping Maraxus shrinks him") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Maraxus of Keld")
                .withCardOnBattlefield(1, "Ornithopter")
                .withCardOnBattlefield(1, "Forest")
                .withCardOnBattlefield(1, "Llanowar Elves")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant", tapped = true)
                .build()
            val warrior = game.findPermanent("Maraxus of Keld")!!
            game.state.projectedState.getPower(warrior) shouldBe 4
            game.state.projectedState.getToughness(warrior) shouldBe 4
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Maraxus of Keld" to 2)).error shouldBe null
            game.state.projectedState.getPower(warrior) shouldBe 3
        }
    }
}
