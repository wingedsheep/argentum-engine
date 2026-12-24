package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.afc.cards.HellishRebuke
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class HellishRebukeScenarioTest : FunSpec({
    test("a creature damaging the caster is sacrificed and its controller loses life") {
        val game = GameTestDriver()
        game.registerCards(TestCards.all + listOf(HellishRebuke))
        game.initMirrorMatch(Deck.of("Island" to 40))
        game.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val player = game.activePlayer!!
        val opponent = game.getOpponent(player)
        game.putCreatureOnBattlefield(opponent, "Savannah Lions")
        game.passPriorityUntil(Step.PRECOMBAT_MAIN, opponent)
        game.passPriority(opponent)
        game.giveMana(player, Color.BLACK, 3)
        val spell = game.putCardInHand(player, HellishRebuke.name)
        game.castSpell(player, spell).error shouldBe null
        game.bothPass()
        game.passPriorityUntil(Step.DECLARE_ATTACKERS)
        val attacker = game.findPermanent(opponent, "Savannah Lions")!!
        game.declareAttackers(opponent, listOf(attacker), player).error shouldBe null
        game.passPriorityUntil(Step.END_COMBAT)
        game.getLifeTotal(player) shouldBe 18
        game.getLifeTotal(opponent) shouldBe 18
        game.assertInGraveyard(opponent, "Savannah Lions")
    }
})
