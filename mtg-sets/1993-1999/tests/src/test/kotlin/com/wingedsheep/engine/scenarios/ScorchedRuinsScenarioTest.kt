package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ScorchedRuinsScenarioTest : ScenarioTestBase() {
    init {
        test("two untapped lands are paid before entry") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Plains")
                .withCardOnBattlefield(1, "Forest")
                .withCardInHand(1, "Scorched Ruins")
                .withCardOnBattlefield(1, "Island", tapped = true)
                .build()
            game.execute(PlayLand(game.player1Id, game.findCardsInHand(1, "Scorched Ruins").single())).error shouldBe null
            game.isOnBattlefield("Scorched Ruins") shouldBe false
            val pick = game.getPendingDecision() as SelectCardsDecision
            pick.minSelections shouldBe 2
            pick.options.size shouldBe 2
            game.selectCards(pick.options).error shouldBe null
            game.isOnBattlefield("Scorched Ruins") shouldBe true
            game.isOnBattlefield("Island") shouldBe true
            game.isInGraveyard(1, "Plains") shouldBe true
            game.isInGraveyard(1, "Forest") shouldBe true
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Scorched Ruins")!!,
                cardRegistry.getCard("Scorched Ruins")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()
            game.state.getEntity(game.player1Id)!!.get<ManaPoolComponent>()!!.colorless shouldBe 4
        }

        test("a single land cannot pay even part of the cost") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Forest")
                .withCardInHand(1, "Scorched Ruins")
                .build()
            game.execute(PlayLand(game.player1Id, game.findCardsInHand(1, "Scorched Ruins").single())).error shouldBe null
            game.isInGraveyard(1, "Scorched Ruins") shouldBe true
            game.isOnBattlefield("Forest") shouldBe true
            game.state.stack.isEmpty() shouldBe true
        }
    }
}
