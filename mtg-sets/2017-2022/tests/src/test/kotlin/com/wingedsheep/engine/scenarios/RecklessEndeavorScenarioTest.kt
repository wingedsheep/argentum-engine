package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.afc.cards.RecklessEndeavor
import com.wingedsheep.mtg.sets.tokens.PredefinedTokens
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class RecklessEndeavorScenarioTest : FunSpec({
    test("choosing the second result assigns the first to Treasures") {
        val game = GameTestDriver()
        game.registerCards(TestCards.all + RecklessEndeavor + PredefinedTokens.Treasure)
        game.initMirrorMatch(Deck.of("Island" to 40))
        game.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val player = game.activePlayer!!
        val spell = game.putCardInHand(player, RecklessEndeavor.name)
        game.giveMana(player, Color.RED, 7)
        game.castSpell(player, spell).error shouldBe null
        val rolls = game.bothPass().events.filterIsInstance<DiceRolledEvent>().single()
        rolls.sides shouldBe 12
        rolls.results.size shouldBe 2
        val decision = game.state.pendingDecision as ChooseOptionDecision
        decision.options[1] shouldBe "Damage ${rolls.results[1]}, Treasures ${rolls.results[0]}"
        game.submitDecision(player, OptionChosenResponse(decision.id, 1)).error shouldBe null
        game.getPermanents(player).count { game.getCardName(it) == "Treasure" } shouldBe rolls.results[0]
    }
})
