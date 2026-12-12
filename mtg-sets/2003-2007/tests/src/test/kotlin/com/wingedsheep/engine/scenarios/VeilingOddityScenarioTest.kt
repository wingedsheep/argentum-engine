package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.OrderTriggersDecision
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.core.TriggerOrderResponse
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.plc.cards.VeilingOddity
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Veiling Oddity (PLC #51): its exile trigger makes every creature unblockable, later arrivals included. */
class VeilingOddityScenarioTest : FunSpec({

    test("creatures can't be blocked that turn, including the Oddity cast after the ability resolved") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(VeilingOddity))
        driver.initMirrorMatch(deck = Deck.of("Island" to 40))
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val bears = driver.putCreatureOnBattlefield(me, "Grizzly Bears")
        val blocker = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")
        val oddity = driver.putCardInHand(me, "Veiling Oddity")
        driver.giveMana(me, Color.BLUE, 2)
        driver.submitSuccess(SuspendCardFromHand(me, oddity))

        driver.replaceState(driver.state.withManualTriggerOrdering(me, true))
        repeat(4) {
            do {
                driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
                driver.passPriorityUntil(Step.UPKEEP)
            } while (driver.activePlayer != me)
            driver.bothPass()
        }
        // The default order casts the Oddity first; put its own ability ahead of the cast.
        val order = driver.pendingDecision as OrderTriggersDecision
        driver.submitDecision(me, TriggerOrderResponse(order.id, listOf(1, 0)))
        driver.state.stack.size shouldBe 2
        driver.bothPass() // creatures can't be blocked this turn
        driver.state.stack.size shouldBe 1
        driver.findPermanent(me, "Veiling Oddity") shouldBe null
        driver.bothPass() // suspend's cast trigger
        driver.submitYesNo(me, true)
        driver.bothPass()
        driver.findPermanent(me, "Veiling Oddity") shouldBe oddity

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(me, listOf(bears, oddity), opponent).outcome shouldBe Outcome.Done
        driver.passPriorityUntil(Step.DECLARE_BLOCKERS)
        driver.declareBlockers(opponent, mapOf(blocker to listOf(bears))).outcome shouldNotBe Outcome.Done
        driver.declareBlockers(opponent, mapOf(blocker to listOf(oddity))).outcome shouldNotBe Outcome.Done
        driver.declareBlockers(opponent, emptyMap()).outcome shouldBe Outcome.Done
        driver.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        driver.getLifeTotal(opponent) shouldBe 16
    }
})
