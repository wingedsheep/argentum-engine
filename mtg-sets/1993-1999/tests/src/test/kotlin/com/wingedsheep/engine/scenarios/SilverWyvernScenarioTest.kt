package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class SilverWyvernScenarioTest : ScenarioTestBase() {
    init {
        test("Only another creature can receive the Bolt") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Silver Wyvern")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Island", 1)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            val wyvern = game.findPermanent("Silver Wyvern")!!
            val bear = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Lightning Bolt", wyvern).error shouldBe null
            game.execute(ActivateAbility(
                game.player1Id, wyvern, cardRegistry.getCard("Silver Wyvern")!!.activatedAbilities.single().id,
                listOf(ChosenTarget.Spell(game.state.stack.last()))
            )).error shouldBe null
            game.resolveStack()
            (game.getPendingDecision() as SelectCardsDecision).options shouldBe listOf(bear)
            game.selectCards(listOf(bear)).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
        }
    }
}
