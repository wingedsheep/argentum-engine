package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/** Force of Savagery — An 8/0 needs help to survive entering. */
class ForceOfSavageryScenarioTest : ScenarioTestBase() {

    init {
        test("on its own it dies as it enters") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Force of Savagery")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Force of Savagery").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Force of Savagery") shouldBe true
        }

        test("with a toughness boost already out it stays as a 9/1 trampler") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Glorious Anthem")
                .withCardInHand(1, "Force of Savagery")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Force of Savagery").error shouldBe null
            game.resolveStack()
            val force = game.findPermanent("Force of Savagery")!!
            game.state.projectedState.getPower(force) shouldBe 9
            game.state.projectedState.getToughness(force) shouldBe 1
            game.state.projectedState.hasKeyword(force, Keyword.TRAMPLE) shouldBe true
        }
    }
}
