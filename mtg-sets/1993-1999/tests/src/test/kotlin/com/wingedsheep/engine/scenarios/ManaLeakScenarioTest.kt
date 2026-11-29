package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.sth.cards.ManaLeak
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
 * Mana Leak (STH #36) — {1}{U} Instant. "Counter target spell unless its controller pays {3}."
 */
class ManaLeakScenarioTest : FunSpec({
    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(ManaLeak))
        initMirrorMatch(deck = Deck.of("Island" to 20, "Mountain" to 20), startingLife = 20)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    /** [caster] bolts [me]; [me] answers with Mana Leak targeting the Bolt. */
    fun GameTestDriver.leakABolt(me: EntityId, caster: EntityId) {
        val bolt = putCardInHand(caster, "Lightning Bolt")
        val leak = putCardInHand(me, "Mana Leak")
        giveMana(caster, Color.RED, 1)
        giveMana(me, Color.BLUE, 1)
        giveColorlessMana(me, 1)
        passPriority(me)
        submit(CastSpell(caster, bolt, targets = listOf(ChosenTarget.Player(me)), paymentStrategy = PaymentStrategy.FromPool))
            .error shouldBe null
        passPriority(caster)
        submit(CastSpell(me, leak, targets = listOf(ChosenTarget.Spell(bolt)), paymentStrategy = PaymentStrategy.FromPool))
            .error shouldBe null
    }

    test("declining to pay {3} counters the spell") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        d.leakABolt(me, opp)
        d.giveColorlessMana(opp, 3)

        d.bothPass()
        d.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        d.submitYesNo(opp, false)

        withClue("the Bolt was countered") {
            d.getGraveyardCardNames(opp) shouldContain "Lightning Bolt"
        }
        d.assertLifeTotal(me, 20)
    }

    test("paying {3} lets the spell resolve") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        d.leakABolt(me, opp)
        d.giveColorlessMana(opp, 3)

        d.bothPass()
        d.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        d.submitYesNo(opp, true)

        d.bothPass()
        d.assertLifeTotal(me, 17)
    }
})
