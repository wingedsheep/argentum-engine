package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GoblinSnowmanScenarioTest : ScenarioTestBase() {
    init {
        test("blocking prevents combat damage both ways") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Goblin Snowman")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Goblin Snowman" to listOf("Hill Giant"))).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.isOnBattlefield("Goblin Snowman") shouldBe true
            game.isOnBattlefield("Hill Giant") shouldBe true
            game.getLifeTotal(2) shouldBe 20
        }
    }
}
