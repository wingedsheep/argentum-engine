package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class RiseAndShineScenarioTest : ScenarioTestBase() {

    init {
        test("overload animates every noncreature artifact you control but skips existing creatures") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Rise and Shine")
                .withLandsOnBattlefield(1, "Island", 6)
                .withCardOnBattlefield(1, "Ornithopter")
                .withCardOnBattlefield(1, "Sol Ring")
                .withCardOnBattlefield(1, "Mind Stone")
                .withCardOnBattlefield(2, "Fellwar Stone")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellWithOverload(1, "Rise and Shine").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val projected = game.state.projectedState
            for (name in listOf("Sol Ring", "Mind Stone")) {
                val id = game.findPermanent(name)!!
                projected.isCreature(id) shouldBe true
                projected.getPower(id) shouldBe 4
            }
            projected.getPower(game.findPermanent("Ornithopter")!!) shouldBe 0
            projected.isCreature(game.findPermanent("Fellwar Stone")!!) shouldBe false
        }
    }
}
