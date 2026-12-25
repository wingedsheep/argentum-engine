package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class KorokLiberatedRageScenarioTest : ScenarioTestBase() {
    init {
        test("attacking without Korok does not trigger battlefront") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Korok, Liberated Rage")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.state.stack.size shouldBe 0
        }

        test("attacking the same player twice counts once and boosts even the creatures that stayed back") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Korok, Liberated Rage")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Raging Goblin")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            game.declareAttackers(mapOf("Korok, Liberated Rage" to 2, "Grizzly Bears" to 2)).error shouldBe null
            game.resolveStack()

            val board = game.state.projectedState
            board.getPower(game.findPermanent("Korok, Liberated Rage")!!) shouldBe 3
            board.getToughness(game.findPermanent("Grizzly Bears")!!) shouldBe 3
            board.getPower(game.findPermanent("Raging Goblin")!!) shouldBe 2
        }
    }
}
