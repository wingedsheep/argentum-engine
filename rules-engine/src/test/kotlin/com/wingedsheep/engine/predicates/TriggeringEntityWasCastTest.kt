package com.wingedsheep.engine.predicates

import com.wingedsheep.engine.event.TriggerContext
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.handlers.effects.permanent.control.GainControlExecutor
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.components.battlefield.CastFromHandComponent
import com.wingedsheep.engine.state.components.battlefield.WasCastComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.EntitySnapshot
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.state.components.stack.captureLastKnown
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.conditions.Condition
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * "If it was cast" versus "if **you** cast it [from your hand]" about a triggering permanent
 * ([com.wingedsheep.sdk.scripting.conditions.TriggeringEntityWasCast]). The caster is recorded on
 * the spell when it's cast, so it survives a control change on the stack, and is carried onto the
 * permanent and into its last-known record.
 */
class TriggeringEntityWasCastTest : FunSpec({

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    val evaluator = PredicateEvaluator(cardRegistry = null)
    val zones = ZoneTransitionService(CardRegistry(), predicateEvaluator = evaluator)

    fun GameTestDriver.holds(
        condition: Condition,
        entity: EntityId,
        you: EntityId = player1,
        departed: EntitySnapshot? = null,
    ): Boolean = evaluator.conditions.evaluate(
        state,
        condition,
        EffectContext(
            sourceId = null,
            controllerId = you,
            triggeringEntityId = entity,
            triggerContext = TriggerContext(triggeringEntityId = entity, triggeringLastKnownSnapshot = departed),
        ),
    )

    val wasCast = Conditions.TriggeringEntityWasCast
    val youCast = Conditions.YouCastTriggeringEntity()
    val youCastFromHand = Conditions.YouCastTriggeringEntity(Zone.HAND)

    fun GameTestDriver.castBears(): EntityId {
        val bears = putCardInHand(player1, "Grizzly Bears")
        giveMana(player1, Color.GREEN, 2)
        castSpell(player1, bears).error shouldBe null
        return bears
    }

    test("only the caster cast it") {
        val d = driver()
        val bears = d.castBears()
        d.bothPass()

        d.holds(wasCast, bears, you = d.player2) shouldBe true
        d.holds(youCast, bears) shouldBe true
        d.holds(youCastFromHand, bears) shouldBe true
        d.holds(Conditions.YouCastTriggeringEntity(Zone.GRAVEYARD), bears) shouldBe false
        d.holds(youCast, bears, you = d.player2) shouldBe false
        d.holds(youCastFromHand, bears, you = d.player2) shouldBe false
    }

    test("a spell stolen on the stack was still cast by its original caster") {
        val d = driver()
        val bears = d.castBears()
        val spell = d.state.getEntity(bears)!!.get<SpellOnStackComponent>()!!
        d.replaceState(GainControlExecutor.setSpellController(d.state, bears, spell, d.player2))
        d.bothPass()

        d.getController(bears) shouldBe d.player2
        d.holds(youCastFromHand, bears, you = d.player1) shouldBe true
        d.holds(youCast, bears, you = d.player2) shouldBe false
        d.holds(wasCast, bears, you = d.player2) shouldBe true
    }

    test("a card you cast from another player's hand wasn't cast from your hand") {
        val d = driver()
        val bears = d.castBears()
        d.bothPass()
        d.replaceState(d.state.updateEntity(bears) {
            it.with(it.get<CardComponent>()!!.copy(ownerId = d.player2))
        })

        d.holds(youCast, bears) shouldBe true
        d.holds(youCastFromHand, bears) shouldBe false
        d.holds(youCastFromHand, bears, you = d.player2) shouldBe false
    }

    test("a permanent that wasn't cast satisfies none of them") {
        val d = driver()
        val bears = d.putCardInHand(d.player1, "Grizzly Bears")
        d.replaceState(zones.moveToZone(d.state, bears, Zone.BATTLEFIELD).state)

        listOf(wasCast, youCast, youCastFromHand).forEach { d.holds(it, bears) shouldBe false }
    }

    test("once it has left, the answer comes from its last-known record") {
        val d = driver()
        val bears = d.castBears()
        d.bothPass()
        val departed = captureLastKnown(d.state, bears)
        departed.castBy shouldBe d.player1
        d.replaceState(zones.moveToZone(d.state, bears, Zone.GRAVEYARD).state)
        d.state.getEntity(bears)!!.get<WasCastComponent>() shouldBe null
        d.state.getEntity(bears)!!.get<CastFromHandComponent>() shouldBe null

        d.holds(youCastFromHand, bears) shouldBe false
        d.holds(youCastFromHand, bears, departed = departed) shouldBe true
        d.holds(wasCast, bears, you = d.player2, departed = departed) shouldBe true
        d.holds(youCastFromHand, bears, you = d.player2, departed = departed) shouldBe false
    }
})
