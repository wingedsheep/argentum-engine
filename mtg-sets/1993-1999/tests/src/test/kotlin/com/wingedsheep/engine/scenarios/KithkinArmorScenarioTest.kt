package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class KithkinArmorScenarioTest : ScenarioTestBase() {
    init {
        test("sacrificing the Aura still protects its former host from the chosen spell") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Kithkin Armor", "Grizzly Bears")
                .withCardInHand(2, "Lightning Bolt")
                .withCardOnBattlefield(2, "Mountain")
                .withActivePlayer(2).withPriorityPlayer(2)
                .build()
            game.castSpell(2, "Lightning Bolt", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            val bolt = game.state.stack.last()
            game.passPriority()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Kithkin Armor")!!,
                cardRegistry.getCard("Kithkin Armor")!!.script.activatedAbilities.single().id
            )).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Kithkin Armor") shouldBe true
            when (val choice = game.getPendingDecision()) {
                is SelectCardsDecision -> game.selectCards(listOf(bolt)).error shouldBe null
                is ChooseOptionDecision -> game.submitDecision(OptionChosenResponse(
                    choice.id, choice.options.indexOf("Lightning Bolt")
                )).error shouldBe null
                else -> error("Expected a damage source choice, got $choice")
            }
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}
