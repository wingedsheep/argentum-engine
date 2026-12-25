package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ReboundScenarioTest : ScenarioTestBase() {
    init {
        test("A Bolt targeting a player can only move to the other player") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Lightning Bolt")
                .withCardInHand(1, "Rebound")
                .withLandsOnBattlefield(1, "Island", 2)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            game.castSpellTargetingPlayer(1, "Lightning Bolt", 1).error shouldBe null
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Rebound").single(),
                listOf(ChosenTarget.Spell(game.state.stack.last()))
            )).error shouldBe null
            game.resolveStack()
            (game.getPendingDecision() as SelectCardsDecision).options shouldBe listOf(game.player2Id)
            game.selectCards(listOf(game.player2Id)).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 17
        }
    }
}
