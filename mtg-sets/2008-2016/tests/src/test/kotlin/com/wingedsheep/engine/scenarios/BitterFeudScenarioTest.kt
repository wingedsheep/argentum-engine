package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.c14.cards.BitterFeud
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class BitterFeudScenarioTest : FunSpec({
    test("only damage between the chosen pair is doubled") {
        val game = GameTestDriver().apply { registerCards(TestCards.all + BitterFeud) }
        val (you, first, second) = game.initMultiplayer(List(3) { Deck.of("Swamp" to 40) }, startingPlayer = 0)
        game.passPriorityUntil(Step.PRECOMBAT_MAIN)
        game.giveMana(you, Color.RED, 7)
        game.castSpell(you, game.putCardInHand(you, "Bitter Feud")).error shouldBe null
        while (game.stackSize > 0 && !game.isPaused) game.passPriority(game.state.priorityPlayerId!!)
        val choice = game.state.pendingDecision as ChooseOptionDecision
        choice.options.size shouldBe 3
        game.submitDecision(you, OptionChosenResponse(choice.id, 0)).error shouldBe null
        for (target in listOf(first, second)) {
            val spell = game.putCardInHand(you, "Lightning Bolt")
            game.castSpell(you, spell, listOf(target)).error shouldBe null
            while (game.stackSize > 0) game.passPriority(game.state.priorityPlayerId!!).error shouldBe null
        }
        game.getLifeTotal(first) shouldBe 14
        game.getLifeTotal(second) shouldBe 17
    }
})
