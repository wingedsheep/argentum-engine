package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.MistmeadowSkulk
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Mistmeadow Skulk — {1}{W} Creature — Kithkin Rogue 1/1.
 * "Lifelink, protection from mana value 3 or greater"
 *
 * A mana-value-3 spell can't target it, a mana-value-1 one can; a mana-value-3 creature can't
 * block it, a mana-value-1 one can; its combat damage gains its controller life.
 */
class MistmeadowSkulkScenarioTest : FunSpec({

    fun driver() = GameTestDriver().also {
        it.registerCards(TestCards.all + MistmeadowSkulk)
        it.initMirrorMatch(Deck.of("Plains" to 40), skipMulligans = true, startingPlayer = 0)
        it.passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("a spell of mana value 3 or more can't target it; Lightning Bolt can") {
        val d = driver()
        val skulk = d.putCreatureOnBattlefield(d.player2, "Mistmeadow Skulk")
        // Stoke the Flames has mana value 4.
        val stoke = d.putCardInHand(d.player1, "Stoke the Flames")
        d.giveMana(d.player1, Color.RED, 5)
        d.castSpell(d.player1, stoke, listOf(skulk)).error shouldNotBe null
        val bolt = d.putCardInHand(d.player1, "Lightning Bolt")
        d.castSpell(d.player1, bolt, listOf(skulk)).error shouldBe null
        d.bothPass()
        d.state.getBattlefield().contains(skulk) shouldBe false
    }

    test("a mana-value-3 creature can't block it; a mana-value-1 one can, and lifelink gains life") {
        val d = driver()
        val skulk = d.putCreatureOnBattlefield(d.player1, "Mistmeadow Skulk")
        d.removeSummoningSickness(skulk)
        val courser = d.putCreatureOnBattlefield(d.player2, "Centaur Courser")
        val lions = d.putCreatureOnBattlefield(d.player2, "Savannah Lions")
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(d.player1, listOf(skulk), d.player2).error shouldBe null
        d.bothPass()
        d.declareBlockers(d.player2, mapOf(courser to listOf(skulk))).error shouldNotBe null
        d.declareBlockers(d.player2, mapOf(lions to listOf(skulk))).error shouldBe null
        val life = d.getLifeTotal(d.player1)
        d.passPriorityUntil(Step.END_COMBAT)
        d.getLifeTotal(d.player1) shouldBe life + 1
        // Its 1 damage kills the 2/1 Lions, which kill it back.
        d.state.getBattlefield().contains(lions) shouldBe false
        d.state.getBattlefield().contains(skulk) shouldBe false
    }
})
