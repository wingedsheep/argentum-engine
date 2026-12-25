package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class RoarOfResistanceScenarioTest : ScenarioTestBase() {

    init {
        test("paying for the attack also boosts creatures attacking opposing planeswalkers") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Roar of Resistance")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Jace Beleren")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)

            game.declareAttackersWithPermanentTargets(
                permanentAttackers = mapOf("Grizzly Bears" to "Jace Beleren")
            ).error shouldBe null
            game.resolveStack()
            if (game.getPendingDecision() is YesNoDecision) game.answerYesNo(true).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 4
        }
    }
}
