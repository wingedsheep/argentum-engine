package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class PhantomWingsScenarioTest : ScenarioTestBase() {
    init {
        test("the sacrificed Aura remembers its host and returns it to its owner") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardAttachedTo(1, "Phantom Wings", "Grizzly Bears")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Phantom Wings")!!,
                cardRegistry.getCard("Phantom Wings")!!.activatedAbilities.single().id
            )).error shouldBe null
            game.isInGraveyard(1, "Phantom Wings") shouldBe true
            game.resolveStack()
            game.isInHand(2, "Grizzly Bears") shouldBe true
        }
    }
}
