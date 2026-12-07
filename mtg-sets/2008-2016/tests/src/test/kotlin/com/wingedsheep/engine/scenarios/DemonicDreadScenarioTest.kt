package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.DemonicDread
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Demonic Dread (Alara Reborn #38) — {1}{B}{R} Sorcery.
 *
 * "Cascade. Target creature can't block this turn."
 */
class DemonicDreadScenarioTest : FunSpec({

    test("the targeted creature can't block this turn") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + DemonicDread)
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)

        val attacker = driver.putCreatureOnBattlefield(me, "Grizzly Bears")
        driver.removeSummoningSickness(attacker)
        val blocker = driver.putCreatureOnBattlefield(opponent, "Centaur Courser")

        // Cascade hits Lightning Bolt (MV 1 < 3); decline to cast it.
        driver.putCardOnTopOfLibrary(me, "Lightning Bolt")
        val dread = driver.putCardInHand(me, "Demonic Dread")
        driver.giveMana(me, Color.BLACK, 1)
        driver.giveMana(me, Color.RED, 1)
        driver.giveColorlessMana(me, 1)
        driver.castSpell(me, dread, listOf(blocker)).outcome shouldBe Outcome.Done
        var guard = 0
        while (driver.state.stack.isNotEmpty() && guard++ < 10) {
            if (driver.pendingDecision is YesNoDecision) driver.submitYesNo(me, false) else driver.bothPass()
        }

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(me, listOf(attacker), opponent).outcome shouldBe Outcome.Done
        driver.passPriorityUntil(Step.DECLARE_BLOCKERS)

        driver.declareBlockers(opponent, mapOf(blocker to listOf(attacker))).outcome shouldNotBe Outcome.Done
    }
})
