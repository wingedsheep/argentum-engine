package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class HipparionScenarioTest : ScenarioTestBase() {
    init {
        fun block(attacker: String): TestGame {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hipparion")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            game.declareAttackers(mapOf("Hill Giant" to 2, "Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Hipparion" to listOf(attacker))).error shouldBe null
            return game
        }

        test("only blocking an attacker with power at least three costs mana") {
            val payment = block("Hill Giant").getPendingDecision() as SelectManaSourcesDecision
            payment.requiredCost shouldBe "{1}"
            payment.availableSources.isEmpty() shouldBe true
            block("Grizzly Bears").hasPendingDecision() shouldBe false
        }
    }
}
