package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class RumbleweedScenarioTest : ScenarioTestBase() {
    init {
        test("Land cards discount the spell and only other creatures receive the bonus") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardInHand(1, "Rumbleweed")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Forest")
                .withCardInGraveyard(1, "Mountain")
                .withLandsOnBattlefield(1, "Forest", 9)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Rumbleweed").error shouldBe null
            game.resolveStack()

            val projected = game.state.projectedState
            val bears = game.findPermanent("Grizzly Bears")!!
            projected.getPower(bears) shouldBe 5
            projected.hasKeyword(bears, Keyword.TRAMPLE) shouldBe true
            projected.getPower(game.findPermanent("Rumbleweed")!!) shouldBe 8
        }
    }
}
