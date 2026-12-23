package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class IceCauldronScenarioTest : ScenarioTestBase() {
    init {
        test("a mixed activation payment can only cast the exiled card") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ice Cauldron")
                .withCardInHand(1, "Grizzly Bears")
                .withCardInHand(1, "Llanowar Elves")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withLandsOnBattlefield(1, "Island", 1)
                .build()
            val cauldron = game.findPermanent("Ice Cauldron")!!
            val abilities = cardRegistry.getCard("Ice Cauldron")!!.script.activatedAbilities
            game.execute(ActivateAbility(game.player1Id, cauldron, abilities[0].id, xValue = 2)).error shouldBe null
            game.isInHand(1, "Grizzly Bears") shouldBe true
            game.resolveStack()
            game.selectCards(game.findCardsInHand(1, "Grizzly Bears")).error shouldBe null
            game.isInExile(1, "Grizzly Bears") shouldBe true
            game.state = game.state.updateEntity(cauldron) { it.without<TappedComponent>() }
            game.execute(ActivateAbility(game.player1Id, cauldron, abilities[1].id)).error shouldBe null
            game.state.stack.size shouldBe 0
            (game.castSpell(1, "Llanowar Elves").error != null) shouldBe true
            game.castSpellFromExile(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }

        test("recharging without exiling keeps the mana for the last card exiled") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ice Cauldron")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .build()
            val cauldron = game.findPermanent("Ice Cauldron")!!
            val abilities = cardRegistry.getCard("Ice Cauldron")!!.script.activatedAbilities
            fun untap() { game.state = game.state.updateEntity(cauldron) { it.without<TappedComponent>() } }
            game.execute(ActivateAbility(game.player1Id, cauldron, abilities[0].id, xValue = 0)).error shouldBe null
            game.resolveStack()
            game.selectCards(game.findCardsInHand(1, "Grizzly Bears")).error shouldBe null
            untap()
            game.execute(ActivateAbility(game.player1Id, cauldron, abilities[1].id)).error shouldBe null
            untap()
            game.execute(ActivateAbility(game.player1Id, cauldron, abilities[0].id, xValue = 2)).error shouldBe null
            game.resolveStack()
            if (game.hasPendingDecision()) game.skipSelection().error shouldBe null
            untap()
            game.execute(ActivateAbility(game.player1Id, cauldron, abilities[1].id)).error shouldBe null
            game.castSpellFromExile(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}
