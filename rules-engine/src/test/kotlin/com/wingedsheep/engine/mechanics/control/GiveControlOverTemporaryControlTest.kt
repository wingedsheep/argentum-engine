package com.wingedsheep.engine.mechanics.control

import com.wingedsheep.engine.core.ControlChangedEvent
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe

/**
 * `GiveControlToTargetPlayerEffect` to a player who already controls the permanent only through a
 * temporary control effect creates a lasting one of its own (a new layer-2 timestamp), so they keep
 * it after the temporary effect ends — even when the temporary effect only won it back from an
 * opponent's lasting steal. When control doesn't move there is no summoning sickness and no event.
 */
class GiveControlOverTemporaryControlTest : FunSpec({

    val borrow = card("Test Borrow") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell { effect = Effects.GainControl(target(TargetFilter.Creature), Duration.EndOfTurn) }
    }

    // An opponent's lasting steal (Control Magic's role, as a permanent floating effect).
    val steal = card("Test Steal") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell { effect = Effects.GainControl(target(TargetFilter.Creature)) }
    }

    val keep = card("Test Keep") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            effect = Effects.GiveControl(
                permanent = target(TargetFilter.Creature),
                newController = EffectTarget.Controller
            )
        }
    }

    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(borrow, steal, keep))
        initMirrorMatch(deck = Deck.of("Mountain" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.cast(name: String, target: EntityId, caster: EntityId = player1) {
        val holder = state.priorityPlayerId
        if (holder != null && holder != caster) passPriority(holder)
        castSpell(caster, putCardInHand(caster, name), listOf(target)).outcome shouldBe Outcome.Done
        var guard = 0
        while (state.stack.isNotEmpty() && guard++ < 10) bothPass()
    }

    test("giving yourself a creature you hold until end of turn keeps it after the turn ends") {
        val d = driver()
        val creature = d.putCreatureOnBattlefield(d.player2, "Centaur Courser")
        d.cast("Test Borrow", creature)
        d.cast("Test Keep", creature)
        d.state.projectedState.getController(creature) shouldBe d.player1

        d.passPriorityUntil(Step.UPKEEP)
        d.state.projectedState.getController(creature) shouldBe d.player1
    }

    test("winning back your own stolen creature until end of turn, then giving it to yourself, keeps it") {
        val d = driver()
        val creature = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        d.cast("Test Steal", creature, caster = d.player2)
        d.state.projectedState.getController(creature) shouldBe d.player2

        d.cast("Test Borrow", creature)
        d.cast("Test Keep", creature)
        d.passPriorityUntil(Step.UPKEEP)
        d.state.projectedState.getController(creature) shouldBe d.player1
    }

    test("giving yourself a creature you already control gives it no summoning sickness and no control-change event") {
        val d = driver()
        val creature = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        d.removeSummoningSickness(creature)

        d.cast("Test Keep", creature)
        d.state.projectedState.getController(creature) shouldBe d.player1
        d.state.getEntity(creature)!!.has<SummoningSicknessComponent>().shouldBeFalse()
        d.events.none { it is ControlChangedEvent }.shouldBeTrue()
    }
})
