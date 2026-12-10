package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.effects.CounterAllOnStackEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * `CounterAllOnStackEffect.filter` — "counter all spells matching X": untargeted, every spell on
 * the stack the filter matches at resolution is countered, whoever controls it, and the rest stay
 * (Grimoire Thief's "counter all spells with those names"). Without a filter the effect keeps its
 * old reach.
 */
class CounterAllOnStackFilterTest : FunSpec({

    val redSilence = card("Test Red Silence") {
        manaCost = "{U}"
        typeLine = "Instant"
        spell {
            effect = Effects.CounterAllStackObjects(
                abilities = false,
                filter = TargetFilter.SpellOnStack.withColor(Color.RED),
            )
        }
    }
    val fullSilence = card("Test Full Silence") {
        manaCost = "{U}"
        typeLine = "Instant"
        spell {
            effect = Effects.CounterAllStackObjects(abilities = false)
        }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        registerCard(redSilence)
        registerCard(fullSilence)
        initMirrorMatch(deck = Deck.of("Island" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    /**
     * Active player bolts the opponent and, holding priority, casts Giant Growth on a creature;
     * the opponent bolts back and then casts [silence] on top.
     */
    fun GameTestDriver.stackThenCast(silence: String): Triple<com.wingedsheep.sdk.model.EntityId, com.wingedsheep.sdk.model.EntityId, com.wingedsheep.sdk.model.EntityId> {
        val me = state.activePlayerId!!
        val opp = getOpponent(me)
        val bear = putPermanentOnBattlefield(me, "Centaur Courser")
        giveMana(me, Color.RED, 1)
        castSpell(me, putCardInHand(me, "Lightning Bolt"), listOf(opp)).outcome shouldBe Outcome.Done
        val myBolt = state.stack.last()
        giveMana(me, Color.GREEN, 1)
        castSpell(me, putCardInHand(me, "Giant Growth"), listOf(bear)).outcome shouldBe Outcome.Done
        val growth = state.stack.last()
        passPriority(me)

        giveMana(opp, Color.RED, 1)
        submit(
            CastSpell(opp, putCardInHand(opp, "Lightning Bolt"), listOf(ChosenTarget.Player(me)), paymentStrategy = PaymentStrategy.FromPool)
        ).error shouldBe null
        val oppBolt = state.stack.last()
        giveMana(opp, Color.BLUE, 1)
        submit(CastSpell(opp, putCardInHand(opp, silence), paymentStrategy = PaymentStrategy.FromPool)).error shouldBe null
        passPriority(opp)
        passPriority(me) // the silence resolves
        return Triple(myBolt, growth, oppBolt)
    }

    test("counters every matching spell, whoever controls it, and leaves the rest") {
        val d = driver()
        val (myBolt, growth, oppBolt) = d.stackThenCast("Test Red Silence")
        d.state.stack shouldContainExactly listOf(growth)
        d.getGraveyardCardNames(d.player1) shouldContain "Lightning Bolt"
        d.getGraveyardCardNames(d.player2) shouldContain "Lightning Bolt"
        d.state.stack shouldNotContain myBolt
        d.state.stack shouldNotContain oppBolt
    }

    test("without a filter every spell of the selected kind is countered") {
        val d = driver()
        d.stackThenCast("Test Full Silence")
        d.state.stack shouldBe emptyList()
    }

    test("the filter defaults to null so existing cards keep their shape") {
        CounterAllOnStackEffect().filter shouldBe null
        CounterAllOnStackEffect(filter = TargetFilter.SpellOnStack.withColor(Color.RED)).description shouldBe
            "Counter all spells and abilities matching ${TargetFilter.SpellOnStack.withColor(Color.RED).description} your opponents control"
    }
})
