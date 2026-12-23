package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class EnergyStormScenarioTest : ScenarioTestBase() {
    init {
        test("spell damage is prevented and a flier misses its normal untap") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Energy Storm")
                .withCardOnBattlefield(2, "Scryb Sprites", tapped = true)
                .withCardOnBattlefield(2, "Grizzly Bears", tapped = true)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Lightning Bolt")
                .inPhase(Phase.ENDING, Step.END)
                .build()

            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 20
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.getEntity(game.findPermanent("Scryb Sprites")!!)!!.has<TappedComponent>() shouldBe true
            game.state.getEntity(game.findPermanent("Grizzly Bears")!!)!!.has<TappedComponent>() shouldBe false
        }
    }
}
