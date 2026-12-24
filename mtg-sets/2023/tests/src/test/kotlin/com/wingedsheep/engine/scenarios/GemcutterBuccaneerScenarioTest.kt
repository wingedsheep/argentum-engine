package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GemcutterBuccaneerScenarioTest : ScenarioTestBase() {

    init {
        test("a Pirate makes a tapped Treasure that is also Equipment") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Gemcutter Buccaneer")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Gemcutter Buccaneer").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val treasure = game.findPermanent("Treasure")!!
            game.state.getEntity(treasure)!!.has<TappedComponent>() shouldBe true
            game.state.projectedState.hasSubtype(treasure, "Treasure") shouldBe true
            game.state.projectedState.hasSubtype(treasure, "Equipment") shouldBe true
        }
    }
}
