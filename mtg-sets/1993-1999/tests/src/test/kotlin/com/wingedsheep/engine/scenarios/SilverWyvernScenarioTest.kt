package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.engine.core.CastSpell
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
        test("A spell that names the Wyvern three times moves as a whole") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Silver Wyvern")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Seeds of Strength")
                .withLandsOnBattlefield(1, "Island", 1)
                .withLandsOnBattlefield(1, "Forest", 1)
                .withLandsOnBattlefield(1, "Plains", 1)
                .build()
            val wyvern = game.findPermanent("Silver Wyvern")!!
            val bear = game.findPermanent("Grizzly Bears")!!
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Seeds of Strength").single(),
                List(3) { ChosenTarget.Permanent(wyvern) }
            )).error shouldBe null
            game.execute(ActivateAbility(
                game.player1Id, wyvern, cardRegistry.getCard("Silver Wyvern")!!.activatedAbilities.single().id,
                listOf(ChosenTarget.Spell(game.state.stack.last()))
            )).error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(bear)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bear) shouldBe 5
            game.state.projectedState.getPower(wyvern) shouldBe 4
        }
    }
}
