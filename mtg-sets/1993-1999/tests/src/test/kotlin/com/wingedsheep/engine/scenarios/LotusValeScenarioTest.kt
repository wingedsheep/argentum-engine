package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import io.kotest.matchers.shouldBe

class LotusValeScenarioTest : ScenarioTestBase() {
    init {
        test("two untapped lands are paid before entry") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Plains")
                .withCardOnBattlefield(1, "Forest")
                .withCardInHand(1, "Lotus Vale")
                .withCardOnBattlefield(1, "Island", tapped = true)
                .build()
            game.execute(PlayLand(game.player1Id, game.findCardsInHand(1, "Lotus Vale").single())).error shouldBe null
            game.isOnBattlefield("Lotus Vale") shouldBe false
            val pick = game.getPendingDecision() as SelectCardsDecision
            pick.minSelections shouldBe 2
            pick.options.size shouldBe 2
            game.selectCards(pick.options).error shouldBe null
            game.isOnBattlefield("Lotus Vale") shouldBe true
            game.isOnBattlefield("Island") shouldBe true
            game.isInGraveyard(1, "Plains") shouldBe true
            game.isInGraveyard(1, "Forest") shouldBe true
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Lotus Vale")!!,
                cardRegistry.getCard("Lotus Vale")!!.activatedAbilities[0].id,
                manaColorChoice = Color.BLUE
            )).error shouldBe null
            game.resolveStack()
            game.state.getEntity(game.player1Id)!!.get<ManaPoolComponent>()!!.blue shouldBe 3
        }

        test("a single land cannot pay even part of the cost") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Forest")
                .withCardInHand(1, "Lotus Vale")
                .build()
            game.execute(PlayLand(game.player1Id, game.findCardsInHand(1, "Lotus Vale").single())).error shouldBe null
            game.isInGraveyard(1, "Lotus Vale") shouldBe true
            game.isOnBattlefield("Forest") shouldBe true
            game.state.stack.isEmpty() shouldBe true
        }
    }
}
