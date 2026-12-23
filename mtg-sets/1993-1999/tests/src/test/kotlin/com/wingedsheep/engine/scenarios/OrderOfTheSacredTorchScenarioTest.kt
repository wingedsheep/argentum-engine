package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class OrderOfTheSacredTorchScenarioTest : ScenarioTestBase() {
    init {
        test("pays one life to counter a black spell") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Order of the Sacred Torch")
                .withCardOnBattlefield(1, "Swamp")
                .withCardInHand(1, "Dark Ritual")
                .build()

            game.castSpell(1, "Dark Ritual").error shouldBe null
            val ability = cardRegistry.getCard("Order of the Sacred Torch")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Order of the Sacred Torch")!!, ability.id,
                targets = listOf(ChosenTarget.Spell(game.state.stack.single()))
            )).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 19
            game.isInGraveyard(1, "Dark Ritual") shouldBe true
        }
    }
}
