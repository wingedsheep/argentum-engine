package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class InfernalOfferingScenarioTest : FunSpec({
    test("you and a chosen opponent sacrifice, draw and reanimate; the third player is left out") {
        val game = GameTestDriver().apply { registerCards(TestCards.all) }
        val (you, left, right) = game.initMultiplayer(List(3) { Deck.of("Swamp" to 40) }, startingPlayer = 0)
        game.passPriorityUntil(Step.PRECOMBAT_MAIN)
        game.putCreatureOnBattlefield(you, "Grizzly Bears")
        game.putCreatureOnBattlefield(left, "Hill Giant")
        val spared = game.putCreatureOnBattlefield(right, "Serra Angel")
        game.giveMana(you, Color.BLACK, 5)
        game.castSpell(you, game.putCardInHand(you, "Infernal Offering")).error shouldBe null
        val hands = listOf(you, left, right).map(game::getHandSize)
        var guard = 0
        while ((game.stackSize > 0 || game.isPaused) && guard++ < 60) {
            val decision = game.pendingDecision
            when {
                decision is ChooseOptionDecision ->
                    game.submitDecision(you, OptionChosenResponse(decision.id, 0)).error shouldBe null
                decision != null -> game.autoResolveDecision()
                else -> game.passPriority(game.state.priorityPlayerId!!)
            }
        }
        listOf(you, left, right).map(game::getHandSize) shouldBe listOf(hands[0] + 2, hands[1] + 2, hands[2])
        game.findPermanent(you, "Grizzly Bears") shouldNotBe null
        game.findPermanent(left, "Hill Giant") shouldNotBe null
        (spared in game.state.getBattlefield()) shouldBe true
    }
})
