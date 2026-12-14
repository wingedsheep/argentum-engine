package com.wingedsheep.engine.predicates

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.handlers.effects.permanent.control.GainControlExecutor
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.state.components.stack.captureLastKnown
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * "If it was cast", "if **you** cast it [from your hand]" and "if this spell was cast from **your**
 * hand" about the ability's own source ([com.wingedsheep.sdk.scripting.conditions.WasCast]). "You" is
 * the source's controller (CR 109.5), who needn't be the player who cast it.
 */
class SourceWasCastTest : FunSpec({

    // Phage the Untouchable's and the Myojin's clauses side by side, and The Tarrasque's "was cast".
    val witness = card("Cast Witness") {
        manaCost = "{1}{G}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
        triggeredAbility {
            trigger = Triggers.self.enters()
            interveningIf = Conditions.Not(Conditions.YouCastIt(Zone.HAND))
            effect = Effects.LoseLife(5, EffectTarget.Controller)
        }
        triggeredAbility {
            trigger = Triggers.self.enters()
            interveningIf = Conditions.WasCast
            effect = Effects.GainLife(1)
        }
        replacementEffect(
            EntersWithCounters(
                counterType = CounterType.PLUS_ONE_PLUS_ONE, count = 1, selfOnly = true,
                condition = Conditions.YouCastIt(Zone.HAND),
            )
        )
    }

    val sorcery = card("Cast Sorcery") {
        manaCost = "{1}{G}"
        typeLine = "Sorcery"
        spell {
            effect = Effects.Composite(
                listOf(
                    Effects.If(condition = Conditions.YouCastIt(), then = Effects.GainLife(1)),
                    Effects.If(condition = Conditions.WasCastFromHand, then = Effects.GainLife(10)),
                    Effects.If(condition = Conditions.WasCastFromZone(Zone.HAND), then = Effects.GainLife(100)),
                )
            )
        }
    }

    val rebounder = card("Cast Rebounder") {
        manaCost = "{1}{G}"
        typeLine = "Sorcery"
        keywords(Keyword.REBOUND)
        spell { effect = Effects.GainLife(1) }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(witness, sorcery, rebounder))
        initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    val evaluator = PredicateEvaluator(cardRegistry = null)
    val zones = ZoneTransitionService(CardRegistry(), predicateEvaluator = evaluator)

    fun GameTestDriver.cast(name: String): EntityId {
        val spell = putCardInHand(player1, name)
        giveMana(player1, Color.GREEN, 2)
        castSpell(player1, spell).error shouldBe null
        return spell
    }

    fun GameTestDriver.steal(spell: EntityId) = replaceState(
        GainControlExecutor.setSpellController(
            state, spell, state.getEntity(spell)!!.get<SpellOnStackComponent>()!!, player2
        )
    )

    /** As if the card had been cast from player2's hand (Sen Triplets). */
    fun GameTestDriver.ownedByOpponent(id: EntityId) = replaceState(
        state.updateEntity(id) { it.with(it.get<CardComponent>()!!.copy(ownerId = player2)) }
    )

    fun GameTestDriver.resolveAll() {
        var passes = 0
        while (state.stack.isNotEmpty() && passes++ < 10) bothPass()
    }

    fun GameTestDriver.plusCounters(id: EntityId): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    fun GameTestDriver.holds(condition: Condition, context: EffectContext) =
        evaluator.conditions.evaluate(state, condition, context)

    test("the caster's own permanent: you cast it from your hand") {
        val d = driver()
        val id = d.cast("Cast Witness")
        d.resolveAll()

        d.plusCounters(id) shouldBe 1
        d.getLifeTotal(d.player1) shouldBe 21
    }

    test("a player who stole the spell didn't cast it, though it was cast") {
        val d = driver()
        val id = d.cast("Cast Witness")
        d.steal(id)
        d.resolveAll()

        d.getController(id) shouldBe d.player2
        d.plusCounters(id) shouldBe 0
        d.getLifeTotal(d.player2) shouldBe 16
        d.getLifeTotal(d.player1) shouldBe 20
    }

    test("a card you cast from an opponent's hand was cast by you, but not from your hand") {
        val d = driver()
        val id = d.cast("Cast Witness")
        d.ownedByOpponent(id)
        d.resolveAll()

        d.plusCounters(id) shouldBe 0
        d.getLifeTotal(d.player1) shouldBe 16
        val you = EffectContext(sourceId = id, controllerId = d.player1)
        d.holds(Conditions.YouCastIt(), you) shouldBe true
        d.holds(Conditions.YouCastIt(Zone.HAND), you) shouldBe false
        d.holds(Conditions.WasCastFromZone(Zone.HAND), you) shouldBe true
        d.holds(Conditions.WasCastFromHand, EffectContext(sourceId = id, controllerId = d.player2)) shouldBe true
    }

    test("a resolving spell asks the same of its controller") {
        val own = driver()
        own.cast("Cast Sorcery")
        own.resolveAll()
        own.getLifeTotal(own.player1) shouldBe 131

        val stolen = driver()
        stolen.steal(stolen.cast("Cast Sorcery"))
        stolen.resolveAll()
        stolen.getLifeTotal(stolen.player2) shouldBe 120

        val borrowed = driver()
        borrowed.ownedByOpponent(borrowed.cast("Cast Sorcery"))
        borrowed.resolveAll()
        borrowed.getLifeTotal(borrowed.player1) shouldBe 121
    }

    test("while a per-player loop rebinds you, the caster stays the caster") {
        val d = driver()
        val id = d.cast("Cast Sorcery")
        val spell = d.state.getEntity(id)!!.get<SpellOnStackComponent>()!!
        val context = EffectContext.forSpellOnStack(id, spell)
        val iterated = context.copy(controllerId = d.player2, effectControllerId = d.player1)

        d.holds(Conditions.YouCastIt(), context) shouldBe true
        d.holds(Conditions.YouCastIt(), iterated) shouldBe false
        d.holds(Conditions.WasCast, iterated) shouldBe true
    }

    test("once the source has left, the answer comes from its last-known record") {
        val d = driver()
        val id = d.cast("Cast Witness")
        d.resolveAll()
        val departed = captureLastKnown(d.state, id)
        d.replaceState(zones.moveToZone(d.state, id, Zone.GRAVEYARD).state)

        fun context(you: EntityId, known: Boolean) = EffectContext(
            sourceId = id, controllerId = you, lastKnownSourceSnapshot = departed.takeIf { known }
        )
        d.holds(Conditions.YouCastIt(Zone.HAND), context(d.player1, known = true)) shouldBe true
        d.holds(Conditions.YouCastIt(Zone.HAND), context(d.player2, known = true)) shouldBe false
        d.holds(Conditions.YouCastIt(Zone.HAND), context(d.player1, known = false)) shouldBe false
    }

    test("a permanent put onto the battlefield wasn't cast") {
        val d = driver()
        val id = d.putCardInHand(d.player1, "Cast Witness")
        d.replaceState(zones.moveToZone(d.state, id, Zone.BATTLEFIELD).state)

        val you = EffectContext(sourceId = id, controllerId = d.player1)
        listOf(Conditions.WasCast, Conditions.YouCastIt(), Conditions.WasCastFromHand)
            .forEach { d.holds(it, you) shouldBe false }
    }

    // CR 702.88a: "If this spell was cast from your hand, instead of putting it into your graveyard …"
    test("rebound exiles a spell only for the player whose hand it was cast from") {
        val own = driver()
        val mine = own.cast("Cast Rebounder")
        own.resolveAll()
        (mine in own.state.getExile(own.player1)) shouldBe true

        val stolen = driver()
        val taken = stolen.cast("Cast Rebounder")
        stolen.steal(taken)
        stolen.resolveAll()
        (taken in stolen.state.getGraveyard(stolen.player1)) shouldBe true
    }
})
