package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ChargingCinderhornScenarioTest : ScenarioTestBase() {
    init {
        test("a quiet turn puts the first fury counter on before dealing damage") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Charging Cinderhorn")
                .build()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 19
            game.getLifeTotal(2) shouldBe 20
        }

        test("a turn with an attack leaves it quiet") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Charging Cinderhorn")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Charging Cinderhorn" to 2)).error shouldBe null
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 20
        }

        test("the counters add up, and each player is burned on their own end step") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Charging Cinderhorn")
                .withCardInLibrary(1, "Mountain").withCardInLibrary(2, "Mountain")
                .build()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 19
            game.getLifeTotal(2) shouldBe 18
        }
    }
}
