package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class WheelOfMisfortuneScenarioTest : ScenarioTestBase() {
    init {
        test("a tie for the highest and lowest number damages everyone but wheels nobody") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Wheel of Misfortune")
                .withCardInHand(1, "Island")
                .withCardInHand(2, "Swamp")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .apply { repeat(8) { withCardInLibrary(1, "Plains"); withCardInLibrary(2, "Forest") } }
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Wheel of Misfortune").error shouldBe null
            game.resolveStack()
            game.chooseNumber(4).error shouldBe null
            game.chooseNumber(4).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 16
            game.getLifeTotal(2) shouldBe 16
            game.isInHand(1, "Island") shouldBe true
            game.isInHand(2, "Swamp") shouldBe true
        }
    }
}
