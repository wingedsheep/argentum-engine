package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class SilentArbiterScenarioTest : ScenarioTestBase() {
    init {
        test("two attackers are illegal even when the attackers have different names") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Silent Arbiter")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Serra Angel")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf(
                "Grizzly Bears" to 2,
                "Serra Angel" to 2
            )).error shouldNotBe null
        }

        test("only one creature can block, until it loses its abilities") {
            fun declare(humbled: Boolean): String? {
                val board = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Silent Arbiter")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Hill Giant")
                    .withCardOnBattlefield(2, "Serra Angel")
                if (humbled) board.withCardAttachedTo(2, "Darksteel Mutation", "Silent Arbiter")
                val game = board.build()
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                return game.declareBlockers(mapOf(
                    "Hill Giant" to listOf("Grizzly Bears"), "Serra Angel" to listOf("Grizzly Bears"),
                )).error
            }
            declare(humbled = false) shouldNotBe null
            declare(humbled = true) shouldBe null
        }
    }
}
