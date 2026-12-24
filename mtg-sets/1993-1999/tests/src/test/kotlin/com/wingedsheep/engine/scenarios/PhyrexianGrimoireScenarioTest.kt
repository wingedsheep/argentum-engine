package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class PhyrexianGrimoireScenarioTest : ScenarioTestBase() {
    init {
        test("the opponent chooses between the top two cards only") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Phyrexian Grimoire")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withCardInGraveyard(1, "Mountain")
                .withCardInGraveyard(1, "Island")
                .withCardInGraveyard(1, "Forest")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Phyrexian Grimoire")!!,
                cardRegistry.getCard("Phyrexian Grimoire")!!.activatedAbilities[0].id,
                listOf(ChosenTarget.Player(game.player2Id))
            )).error shouldBe null
            game.resolveStack()
            val options = game.getPendingDecision() as SelectCardsDecision
            options.playerId shouldBe game.player2Id
            options.options.size shouldBe 2
            game.selectCards(game.findCardsInGraveyard(1, "Island")).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Island") shouldBe true
            game.isInHand(1, "Forest") shouldBe true
            game.isInGraveyard(1, "Mountain") shouldBe true
        }
    }
}
