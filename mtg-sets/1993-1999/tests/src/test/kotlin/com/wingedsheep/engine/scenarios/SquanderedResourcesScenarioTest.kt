package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class SquanderedResourcesScenarioTest : ScenarioTestBase() {
    private fun sacrifice(land: String): TestGame {
        val game = scenario().withPlayers()
            .withCardOnBattlefield(1, "Squandered Resources")
            .withCardOnBattlefield(1, land, tapped = true)
            .build()
        game.execute(ActivateAbility(
            game.player1Id, game.findPermanent("Squandered Resources")!!,
            cardRegistry.getCard("Squandered Resources")!!.script.activatedAbilities.single().id,
            costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(game.findPermanent(land)!!))
        )).error shouldBe null
        game.isInGraveyard(1, land) shouldBe true
        return game
    }

    private fun TestGame.pool() = state.getEntity(player1Id)!!.get<ManaPoolComponent>()!!

    init {
        test("even a tapped Forest could produce green") {
            sacrifice("Forest").pool().green shouldBe 1
        }

        test("a land without a mana ability still pays the cost") {
            sacrifice("Maze of Ith").pool().total shouldBe 0
        }

        test("colorless is among the types a pain land could produce") {
            val game = sacrifice("Adarkar Wastes")
            val choice = game.state.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
            choice.options.size shouldBe 3
            val colorless = choice.options.indexOfFirst { "{C}" in it }
            game.submitDecision(OptionChosenResponse(choice.id, colorless)).error shouldBe null
            game.pool().colorless shouldBe 1
        }

        test("a snow land adds the type it could produce") {
            sacrifice("Snow-Covered Forest").pool().green shouldBe 1
        }
    }
}
