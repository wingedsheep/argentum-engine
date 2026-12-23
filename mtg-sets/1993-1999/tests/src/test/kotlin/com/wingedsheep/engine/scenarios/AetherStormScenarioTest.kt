package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class AetherStormScenarioTest : ScenarioTestBase() {
    init {
        test("a blocked caster can pay four life to destroy an opponent's Storm") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Aether Storm")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .build()
            val storm = game.findPermanent("Aether Storm")!!
            val ability = cardRegistry.getCard("Aether Storm")!!.script.activatedAbilities.single()
            (game.castSpell(1, "Grizzly Bears").error != null) shouldBe true
            game.execute(ActivateAbility(game.player1Id, storm, ability.id)).error shouldBe null
            game.getLifeTotal(1) shouldBe 16
            game.getLifeTotal(2) shouldBe 20
            game.resolveStack()
            game.isInGraveyard(2, "Aether Storm") shouldBe true
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}
