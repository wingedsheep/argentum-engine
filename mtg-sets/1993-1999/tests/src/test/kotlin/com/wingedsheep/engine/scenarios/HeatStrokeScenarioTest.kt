package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class HeatStrokeScenarioTest : ScenarioTestBase() {
    init {
        test("both sides of a blocked attack die but bystanders survive") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Heat Stroke")
                .withCardOnBattlefield(1, "Llanowar Elves")
                .withCardOnBattlefield(2, "Wall of Stone")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Llanowar Elves" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Wall of Stone" to listOf("Llanowar Elves"))).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.resolveStack()

            game.isInGraveyard(1, "Llanowar Elves") shouldBe true
            game.isInGraveyard(2, "Wall of Stone") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}
