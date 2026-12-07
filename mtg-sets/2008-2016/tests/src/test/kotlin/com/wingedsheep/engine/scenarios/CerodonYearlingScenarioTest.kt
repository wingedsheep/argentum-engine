package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.CerodonYearling
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Cerodon Yearling (Alara Reborn #96) — {R}{W} Creature — Beast 2/2.
 *
 * "Vigilance, haste"
 */
class CerodonYearlingScenarioTest : FunSpec({

    test("it attacks the turn it arrives and doesn't tap to attack") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + CerodonYearling)
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)

        // Freshly entered — only haste lets it attack this turn.
        val yearling = driver.putCreatureOnBattlefield(me, "Cerodon Yearling")

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(me, listOf(yearling), opponent).outcome shouldBe Outcome.Done

        driver.isTapped(yearling) shouldBe false
    }
})
