package com.wingedsheep.engine.mechanics.control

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
import io.kotest.matchers.shouldBe

/**
 * `GiveControlToTargetPlayerEffect` to a player who already controls the permanent only through a
 * temporary control effect creates a lasting one of its own (a new layer-2 timestamp), so they keep
 * it after the temporary effect ends; to the permanent's default controller it is a no-op.
 */
class GiveControlOverTemporaryControlTest : FunSpec({

    val borrow = card("Test Borrow") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell { effect = Effects.GainControl(target(TargetFilter.Creature), Duration.EndOfTurn) }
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
        registerCards(TestCards.all + listOf(borrow, keep))
        initMirrorMatch(deck = Deck.of("Mountain" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.cast(name: String, target: EntityId) {
        castSpell(player1, putCardInHand(player1, name), listOf(target)).outcome shouldBe Outcome.Done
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

    test("giving yourself a creature you already own adds no effect and no summoning sickness") {
        val d = driver()
        val creature = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        d.removeSummoningSickness(creature)
        val before = d.state.floatingEffects.size

        d.cast("Test Keep", creature)
        d.state.projectedState.getController(creature) shouldBe d.player1
        d.state.floatingEffects.size shouldBe before
        d.state.getEntity(creature)!!.has<SummoningSicknessComponent>().shouldBeFalse()
    }
})
