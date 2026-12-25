package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.afc.cards.RodOfAbsorption
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class RodOfAbsorptionScenarioTest : FunSpec({
    test("an opponent’s resolving instant deals its damage and ends up in exile") {
        val game = GameTestDriver()
        game.registerCards(TestCards.all + listOf(RodOfAbsorption))
        game.initMirrorMatch(Deck.of("Island" to 40))
        game.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val player = game.activePlayer!!
        val opponent = game.getOpponent(player)
        game.putPermanentOnBattlefield(opponent, RodOfAbsorption.name)
        val bolt = game.putCardInHand(player, "Lightning Bolt")
        game.giveMana(player, Color.RED)
        game.castSpell(player, bolt, listOf(opponent)).error shouldBe null
        game.assertStackSize(2)
        game.bothPass()
        game.bothPass()
        game.getLifeTotal(opponent) shouldBe 17
        game.getExile(player) shouldBe listOf(bolt)
    }
})
