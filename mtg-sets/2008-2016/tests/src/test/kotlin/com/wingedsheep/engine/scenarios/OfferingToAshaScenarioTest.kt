package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.OfferingToAsha
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Offering to Asha (Alara Reborn #9) — {2}{W}{U} Instant.
 *
 * "Counter target spell unless its controller pays {4}. You gain 4 life."
 *
 * The life gain happens whether or not the tax is paid.
 */
class OfferingToAshaScenarioTest : FunSpec({
    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + OfferingToAsha)
        initMirrorMatch(deck = Deck.of("Island" to 20, "Mountain" to 20), startingLife = 20)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    /** [caster] bolts [me]; [me] answers with Offering to Asha targeting the Bolt. */
    fun GameTestDriver.offerAgainstBolt(me: EntityId, caster: EntityId) {
        val bolt = putCardInHand(caster, "Lightning Bolt")
        val offering = putCardInHand(me, "Offering to Asha")
        giveMana(caster, Color.RED, 1)
        giveMana(me, Color.WHITE, 1)
        giveMana(me, Color.BLUE, 1)
        giveColorlessMana(me, 2)
        passPriority(me)
        submit(CastSpell(caster, bolt, targets = listOf(ChosenTarget.Player(me)), paymentStrategy = PaymentStrategy.FromPool))
            .error shouldBe null
        passPriority(caster)
        submit(CastSpell(me, offering, targets = listOf(ChosenTarget.Spell(bolt)), paymentStrategy = PaymentStrategy.FromPool))
            .error shouldBe null
    }

    test("declining to pay {4} counters the spell, and you gain 4 life") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        d.offerAgainstBolt(me, opp)
        d.giveColorlessMana(opp, 4)

        d.bothPass()
        d.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        d.submitYesNo(opp, false)

        withClue("the Bolt was countered") {
            d.getGraveyardCardNames(opp) shouldContain "Lightning Bolt"
        }
        d.assertLifeTotal(me, 24)
    }

    test("paying {4} lets the spell resolve, and you still gain 4 life") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        d.offerAgainstBolt(me, opp)
        d.giveColorlessMana(opp, 4)

        d.bothPass()
        d.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        d.submitYesNo(opp, true)
        d.assertLifeTotal(me, 24)

        d.bothPass()
        d.assertLifeTotal(me, 21)
    }
})
