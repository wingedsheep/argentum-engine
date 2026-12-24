package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CinderWallScenarioTest : ScenarioTestBase() {
    init {
        test("blocking destroys the wall only at end of combat") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Llanowar Elves")
                .withCardOnBattlefield(2, "Cinder Wall")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Llanowar Elves" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Cinder Wall" to listOf("Llanowar Elves"))).error shouldBe null

            game.resolveStack()
            game.isOnBattlefield("Cinder Wall") shouldBe true
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.resolveStack()

            game.isInGraveyard(2, "Cinder Wall") shouldBe true
        }
    }
}
