package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.afc.cards.BerserkersFrenzy
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class BerserkersFrenzyScenarioTest : FunSpec({
    test("the lower roll is ignored and observers see a single retained die") {
        val game = GameTestDriver()
        game.registerCards(TestCards.all + listOf(BerserkersFrenzy))
        game.initMirrorMatch(Deck.of("Island" to 40))
        game.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val player = game.activePlayer!!
        val spell = game.putCardInHand(player, BerserkersFrenzy.name)
        game.giveMana(player, Color.RED, 3)
        game.castSpell(player, spell).error shouldBe null
        val events = game.bothPass().events
        val dice = events.filterIsInstance<DieRolledEvent>()
        dice.size shouldBe 2
        dice.single { it.ignored }.result shouldBe dice.minOf { it.result }
        events.filterIsInstance<DiceRolledEvent>().single().results shouldBe listOf(dice.maxOf { it.result })
    }
})
