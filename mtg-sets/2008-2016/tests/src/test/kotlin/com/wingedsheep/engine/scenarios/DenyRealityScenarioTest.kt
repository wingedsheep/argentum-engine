package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.DenyReality
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * Deny Reality (Alara Reborn #19) — {3}{U}{B} Sorcery.
 *
 * "Cascade. Return target permanent to its owner's hand."
 */
class DenyRealityScenarioTest : FunSpec({

    test("it returns the target permanent to its owner's hand") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + DenyReality)
        driver.initMirrorMatch(deck = Deck.of("Island" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)

        val bears = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")

        // Cascade hits Lightning Bolt (MV 1 < 5); decline to cast it.
        driver.putCardOnTopOfLibrary(me, "Lightning Bolt")
        val deny = driver.putCardInHand(me, "Deny Reality")
        driver.giveMana(me, Color.BLUE, 1)
        driver.giveMana(me, Color.BLACK, 1)
        driver.giveColorlessMana(me, 3)
        driver.castSpell(me, deny, listOf(bears)).outcome shouldBe Outcome.Done
        var guard = 0
        while (driver.state.stack.isNotEmpty() && guard++ < 10) {
            if (driver.pendingDecision is YesNoDecision) driver.submitYesNo(me, false) else driver.bothPass()
        }

        driver.findPermanent(opponent, "Grizzly Bears") shouldBe null
        driver.getHand(opponent).map { driver.getCardName(it) } shouldContain "Grizzly Bears"
        driver.getGraveyard(me) shouldContain deny
    }
})
