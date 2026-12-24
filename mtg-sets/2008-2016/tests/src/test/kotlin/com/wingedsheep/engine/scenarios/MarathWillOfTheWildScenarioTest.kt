package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class MarathWillOfTheWildScenarioTest : ScenarioTestBase() {
    init {
        test("enters with a counter for each mana spent on the spell") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Marath, Will of the Wild")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withLandsOnBattlefield(1, "Plains", 1)
                .withLandsOnBattlefield(1, "Forest", 1)
                .build()
            game.castSpell(1, "Marath, Will of the Wild").error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Marath, Will of the Wild")!!) shouldBe 3
        }

        test("X counters pay for an X/X Elemental") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Marath, Will of the Wild")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withLandsOnBattlefield(1, "Plains", 1)
                .withLandsOnBattlefield(1, "Forest", 3)
                .build()
            game.castSpell(1, "Marath, Will of the Wild").error shouldBe null
            game.resolveStack()
            val marath = game.findPermanent("Marath, Will of the Wild")!!
            val ability = cardRegistry.getCard("Marath, Will of the Wild")!!.activatedAbilities.single().id
            game.execute(ActivateAbility(game.player1Id, marath, ability, xValue = 0)).error shouldNotBe null

            game.execute(ActivateAbility(game.player1Id, marath, ability, xValue = 2)).error shouldBe null
            (game.getPendingDecision() as? ChooseOptionDecision)?.let {
                game.submitDecision(OptionChosenResponse(it.id, 2)).error shouldBe null
            }
            game.resolveStack()
            (game.getPendingDecision() as? ChooseOptionDecision)?.let {
                game.submitDecision(OptionChosenResponse(it.id, 2)).error shouldBe null
                game.resolveStack()
            }
            game.state.projectedState.getPower(marath) shouldBe 1
            val token = game.state.getBattlefield().single { game.state.getEntity(it)!!.has<TokenComponent>() }
            game.state.projectedState.getPower(token) shouldBe 2
            game.state.projectedState.getToughness(token) shouldBe 2
        }
    }
}
