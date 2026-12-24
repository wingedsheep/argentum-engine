package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class OnWingsOfGoldScenarioTest : ScenarioTestBase() {

    init {
        test("a Zombie token benefits only once even though it matches both categories") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "On Wings of Gold")
                .withCardInHand(1, "Raise Dead")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Walking Corpse")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellTargetingGraveyardCard(1, "Raise Dead", 1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            val token = game.findPermanent("Zombie Token")!!
            val projected = game.state.projectedState
            projected.getPower(token) shouldBe 2
            projected.hasKeyword(token, Keyword.FLYING) shouldBe true
            projected.hasKeyword(game.findPermanent("Walking Corpse")!!, Keyword.FLYING) shouldBe false
        }
    }
}
