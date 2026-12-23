package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class SplinteringWindScenarioTest : ScenarioTestBase() {
    init {
        test("a departing Splinter damages only the ability's controller and that player's creatures") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Splintering Wind")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardOnBattlefield(1, "Mountain")
                .withCardInHand(1, "Lightning Bolt")
                .build()
            val wind = game.findPermanent("Splintering Wind")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            game.execute(ActivateAbility(
                game.player1Id, wind, cardRegistry.getCard("Splintering Wind")!!.script.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Permanent(giant))
            )).error shouldBe null
            game.resolveStack()
            val token = game.state.getBattlefield().single { game.state.projectedState.hasSubtype(it, "Splinter") }
            game.castSpell(1, "Lightning Bolt", token).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 19
            game.getLifeTotal(2) shouldBe 20
            game.state.getEntity(bears)!!.get<DamageComponent>()!!.amount shouldBe 1
            game.state.getEntity(giant)!!.get<DamageComponent>()!!.amount shouldBe 1
        }
    }
}
