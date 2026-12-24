package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GrizzlegomHurloonHeroScenarioTest : ScenarioTestBase() {

    init {
        test("all five land types contribute independently") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzlegom, Hurloon Hero")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withLandsOnBattlefield(1, "Island", 1)
                .withLandsOnBattlefield(1, "Plains", 2)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzlegom, Hurloon Hero" to 2)).error shouldBe null

            game.resolveStack()
            game.getLifeTotal(1) shouldBe 22
            game.getLifeTotal(2) shouldBe 17
            game.handSize(1) shouldBe 1
            game.findPermanents("Soldier Token").size shouldBe 2
            game.state.projectedState.getPower(game.findPermanent("Grizzlegom, Hurloon Hero")!!) shouldBe 5
        }
    }
}
