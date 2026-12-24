package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class EnsnaringBridgeScenarioTest : ScenarioTestBase() {

    init {
        test("attack legality compares projected power to the current number of cards") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ensnaring Bridge")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Forest")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            (game.declareAttackers(mapOf("Grizzly Bears" to 2)).error != null) shouldBe true
        }

        test("Attack limit uses the hand of the defending Bridge controller") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Ensnaring Bridge")
                .withCardInHand(2, "Forest")
                .withCardInHand(2, "Island")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldNotBe null
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
        }
    }
}
