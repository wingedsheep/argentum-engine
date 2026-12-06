package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.wwk.cards.SpellContortion
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Spell Contortion (WWK #38) — {2}{U} Instant, multikicker {1}{U}. "Counter target spell unless its
 * controller pays {2}. Draw a card for each time Spell Contortion was kicked."
 *
 * The draw reads the kick count off the resolving instant, and happens whether or not {2} was paid.
 */
class SpellContortionScenarioTest : FunSpec({
    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(SpellContortion))
        initMirrorMatch(deck = Deck.of("Island" to 20, "Mountain" to 20), startingLife = 20)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    /** [caster] bolts [me]; [me] answers with Spell Contortion kicked [kicks] times targeting the Bolt. */
    fun GameTestDriver.contortABolt(me: EntityId, caster: EntityId, kicks: Int) {
        val bolt = putCardInHand(caster, "Lightning Bolt")
        val contortion = putCardInHand(me, "Spell Contortion")
        giveMana(caster, Color.RED, 1)
        giveMana(me, Color.BLUE, 1 + kicks)
        giveColorlessMana(me, 2 + kicks)
        passPriority(me)
        submit(CastSpell(caster, bolt, targets = listOf(ChosenTarget.Player(me)), paymentStrategy = PaymentStrategy.FromPool))
            .error shouldBe null
        passPriority(caster)
        submit(
            CastSpell(
                me, contortion,
                targets = listOf(ChosenTarget.Spell(bolt)),
                paymentStrategy = PaymentStrategy.FromPool,
                declaredCostSlot = if (kicks > 0) ChoiceSlot.KICKED else null,
                declaredCostTimes = if (kicks > 0) kicks else 1,
            )
        ).error shouldBe null
    }

    test("kicked twice: the controller pays {2}, the Bolt resolves, and you still draw two") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        d.contortABolt(me, opp, kicks = 2)
        d.giveColorlessMana(opp, 2)
        val handBefore = d.getHandSize(me)

        d.bothPass()
        d.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        d.submitYesNo(opp, true)

        d.getHandSize(me) shouldBe handBefore + 2
        d.bothPass()
        d.assertLifeTotal(me, 17)
    }

    test("unkicked: declining to pay counters the spell and draws nothing") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        d.contortABolt(me, opp, kicks = 0)
        d.giveColorlessMana(opp, 2)
        val handBefore = d.getHandSize(me)

        d.bothPass()
        d.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        d.submitYesNo(opp, false)

        d.getGraveyardCardNames(opp) shouldContain "Lightning Bolt"
        d.getHandSize(me) shouldBe handBefore
        d.assertLifeTotal(me, 20)
    }
})
