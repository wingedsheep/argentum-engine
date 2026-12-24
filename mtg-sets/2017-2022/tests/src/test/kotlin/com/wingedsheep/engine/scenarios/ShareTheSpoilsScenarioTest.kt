package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.afc.cards.ShareTheSpoils
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ShareTheSpoilsScenarioTest : FunSpec({
    test("either player can use the shared pile on their own turn and a play replenishes it") {
        val game = GameTestDriver()
        game.registerCards(TestCards.all + listOf(ShareTheSpoils))
        game.initMirrorMatch(Deck.of("Island" to 40))
        game.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val player = game.activePlayer!!
        val opponent = game.getOpponent(player)
        val enchantment = game.putCardInHand(player, ShareTheSpoils.name)
        val bolt = game.putCardOnTopOfLibrary(player, "Lightning Bolt")
        game.giveMana(player, Color.RED, 2)
        game.castSpell(player, enchantment).error shouldBe null
        game.bothPass()
        game.bothPass()
        game.getExile(player) shouldBe listOf(bolt)
        game.getExile(opponent).size shouldBe 1
        game.passPriorityUntil(Step.PRECOMBAT_MAIN, opponent)
        game.giveMana(opponent, Color.BLUE)
        game.castSpell(opponent, bolt, listOf(player)).error shouldBe null
        game.assertStackSize(2)
        game.bothPass()
        game.getExile(opponent).size shouldBe 2
        game.bothPass()
        game.getLifeTotal(player) shouldBe 17
    }
})
