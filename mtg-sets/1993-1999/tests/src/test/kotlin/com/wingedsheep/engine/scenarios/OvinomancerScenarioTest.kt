package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class OvinomancerScenarioTest : ScenarioTestBase() {
    init {
        fun activate(target: String): TestGame {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ovinomancer")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Ovinomancer")!!,
                cardRegistry.getCard("Ovinomancer")!!.script.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Permanent(game.findPermanent(target)!!))
            )).error shouldBe null
            game.isInHand(1, "Ovinomancer") shouldBe true
            game.resolveStack()
            return game
        }

        test("the destroyed creature's controller receives the Sheep") {
            val game = activate("Grizzly Bears")
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            val sheep = game.findPermanents("Sheep Token").single()
            game.state.projectedState.getController(sheep) shouldBe game.player2Id
            game.state.projectedState.getPower(sheep) shouldBe 0
            game.state.projectedState.getToughness(sheep) shouldBe 1
        }

        test("targeting itself leaves no legal target after payment and creates no Sheep") {
            val game = activate("Ovinomancer")
            game.isOnBattlefield("Sheep Token") shouldBe false
        }
    }
}
