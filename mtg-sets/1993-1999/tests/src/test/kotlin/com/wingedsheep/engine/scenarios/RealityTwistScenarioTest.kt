package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.scripting.AbilityId
import io.kotest.matchers.shouldBe

class RealityTwistScenarioTest : ScenarioTestBase() {
    private fun TestGame.pool() = state.getEntity(player1Id)!!.get<ManaPoolComponent>() ?: ManaPoolComponent()

    init {
        test("a Mountain pays for a white creature while Islands still give blue mana") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Reality Twist")
                .withCardOnBattlefield(1, "Mountain")
                .withCardOnBattlefield(1, "Island")
                .withCardInHand(1, "Savannah Lions")
                .withCardInHand(1, "Merfolk of the Pearl Trident")
                .build()
            game.castSpell(1, "Savannah Lions").error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Merfolk of the Pearl Trident").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Savannah Lions") shouldBe true
            game.isOnBattlefield("Merfolk of the Pearl Trident") shouldBe true
        }

        test("a Plateau taps for either replaced color, by hand and automatically") {
            // Plains make red and Mountains make white, so with both types the player picks the order.
            for (color in listOf(Color.RED, Color.WHITE)) {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Reality Twist")
                    .withCardOnBattlefield(1, "Plateau")
                    .build()
                game.execute(ActivateAbility(
                    game.player1Id, game.findPermanent("Plateau")!!, AbilityId.intrinsicMana('W')
                )).error shouldBe null
                val choice = game.getPendingDecision() as ChooseColorDecision
                choice.availableColors shouldBe setOf(Color.RED, Color.WHITE)
                game.submitDecision(ColorChosenResponse(choice.id, color)).error shouldBe null
                game.pool().getAmount(color) shouldBe 1
            }
            for (spell in listOf("Savannah Lions", "Mons's Goblin Raiders")) {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Reality Twist")
                    .withCardOnBattlefield(1, "Plateau")
                    .withCardInHand(1, spell)
                    .build()
                game.castSpell(1, spell).error shouldBe null
            }
        }
    }
}
