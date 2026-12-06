package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Electropotence (ZEN #122) — {2}{R} Enchantment.
 *
 * "Whenever a creature you control enters, you may pay {2}{R}. If you do, that creature deals
 *  damage equal to its power to any target."
 *
 * Pins that the triggering creature's power survives the MayPay pause (target chosen on trigger,
 * payment offered on resolution), that paying deals that much damage, and that declining deals none.
 */
class ElectropotenceScenarioTest : FunSpec({

    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all)
        initMirrorMatch(deck = Deck.of("Mountain" to 40), startingLife = 20)
    }

    fun GameTestDriver.castHillGiantAndAnswer(pay: Boolean): Boolean {
        val you = activePlayer!!
        val opponent = if (you == player1) player2 else player1
        putPermanentOnBattlefield(you, "Electropotence")
        repeat(7) { putLandOnBattlefield(you, "Mountain") } // {3}{R} for the Giant + {2}{R} to pay
        passPriorityUntil(Step.PRECOMBAT_MAIN)
        val giant = putCardInHand(you, "Hill Giant") // 3/3
        castSpell(you, giant)

        // Answer decisions in the engine's order: target (as the trigger goes on the stack) →
        // pay {2}{R}? (as it resolves) → mana sources when paying.
        var answered = false
        var guard = 0
        while (guard++ < 60 && (pendingDecision != null || state.stack.isNotEmpty())) {
            when (pendingDecision) {
                is ChooseTargetsDecision -> submitTargetSelection(you, listOf(opponent))
                is YesNoDecision -> {
                    submitYesNo(you, pay); answered = true
                }
                is SelectManaSourcesDecision -> submitManaAutoPayOrDecline(you, true)
                else -> bothPass()
            }
        }
        return answered
    }

    test("paying {2}{R} makes the entering creature deal damage equal to its power") {
        val d = driver()
        val opponent = if (d.activePlayer == d.player1) d.player2 else d.player1
        d.castHillGiantAndAnswer(pay = true) shouldBe true
        d.getLifeTotal(opponent) shouldBe 17
    }

    test("declining the payment deals no damage") {
        val d = driver()
        val opponent = if (d.activePlayer == d.player1) d.player2 else d.player1
        d.castHillGiantAndAnswer(pay = false) shouldBe true
        d.getLifeTotal(opponent) shouldBe 20
    }
})
