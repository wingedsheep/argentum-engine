package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.afc.cards.MaddeningHex
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class MaddeningHexScenarioTest : FunSpec({
    test("in a duel there is no other opponent to receive the Aura") {
        val game = GameTestDriver()
        game.registerCards(TestCards.all + listOf(MaddeningHex))
        game.initMirrorMatch(Deck.of("Island" to 40))
        game.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val player = game.activePlayer!!
        val opponent = game.getOpponent(player)
        val aura = game.putCardInHand(player, MaddeningHex.name)
        game.giveMana(player, Color.RED, 3)
        game.castSpell(player, aura, listOf(opponent)).error shouldBe null
        game.bothPass()
        game.passPriorityUntil(Step.PRECOMBAT_MAIN, opponent)
        repeat(2) {
            val bolt = game.putCardInHand(opponent, "Lightning Bolt")
            game.giveMana(opponent, Color.RED)
            game.castSpell(opponent, bolt, listOf(player)).error shouldBe null
            val life = game.getLifeTotal(opponent)
            val roll = game.bothPass().events.filterIsInstance<DieRolledEvent>().single()
            game.getLifeTotal(opponent) shouldBe life - roll.result
            game.bothPass()
        }
    }
})
