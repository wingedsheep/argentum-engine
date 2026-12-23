package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class DanceOfTheDeadScenarioTest : ScenarioTestBase() {
    init {
        test("the reanimated creature gets the bonus tapped and is sacrificed if its Aura is destroyed") {
            val game = scenario().withPlayers()
                .withCardInGraveyard(2, "Grizzly Bears")
                .withCardInHand(1, "Dance of the Dead")
                .withCardInHand(1, "Disenchant")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withLandsOnBattlefield(1, "Plains", 2)
                .build()
            game.castSpellTargetingGraveyardCard(1, "Dance of the Dead", 2, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.getEntity(bears)!!.has<TappedComponent>() shouldBe true
            game.state.projectedState.getController(bears) shouldBe game.player1Id
            game.state.projectedState.getPower(bears) shouldBe 3
            game.castSpell(1, "Disenchant", game.findPermanent("Dance of the Dead")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
        }
    }
}
