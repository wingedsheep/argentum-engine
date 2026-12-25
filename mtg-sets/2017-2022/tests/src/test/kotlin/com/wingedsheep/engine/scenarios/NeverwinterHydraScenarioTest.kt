package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.afc.cards.NeverwinterHydra
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class NeverwinterHydraScenarioTest : FunSpec({
    test("the creature enters with the sum of X six-sided dice") {
        val game = GameTestDriver()
        game.registerCards(TestCards.all + listOf(NeverwinterHydra))
        game.initMirrorMatch(Deck.of("Island" to 40))
        game.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val player = game.activePlayer!!
        val hydra = game.putCardInHand(player, NeverwinterHydra.name)
        game.giveMana(player, Color.GREEN, 6)
        game.castXSpell(player, hydra, 2).error shouldBe null
        val rolls = game.bothPass().events.filterIsInstance<DiceRolledEvent>().single()
        rolls.sides shouldBe 6
        rolls.results.size shouldBe 2
        game.state.projectedState.getPower(hydra) shouldBe rolls.results.sum()
        game.state.projectedState.getToughness(hydra) shouldBe rolls.results.sum()
    }
})
