package com.wingedsheep.engine.handlers.effects.stack

import com.wingedsheep.engine.core.CountersAddedEvent
import com.wingedsheep.engine.core.CountersRemovedEvent
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.event.DelayedTriggeredAbility
import com.wingedsheep.engine.event.HeldSpell
import com.wingedsheep.engine.handlers.CapturedObjectBinding
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.bend.BendEvents
import com.wingedsheep.engine.handlers.effects.permanent.types.withIntrinsicComponentsOf
import com.wingedsheep.engine.mechanics.stack.SpellCounterer
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.CopyOfComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.copiableCardComponent
import com.wingedsheep.engine.state.components.identity.isCopyOfSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.state.components.stack.TargetsComponent
import com.wingedsheep.sdk.core.BendType
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.effects.CounterTargetSource
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.effects.ExileTargetSpellEffect
import com.wingedsheep.sdk.scripting.effects.ResumeDelayedSpellEffect
import kotlin.reflect.KClass
import com.wingedsheep.engine.core.Outcome

/**
 * Executor for [ExileTargetSpellEffect] (CR 718, "exile target spell" — Aven Interrupter).
 *
 * Resolves the chosen spell target and delegates to [SpellCounterer.exileSpell], which removes
 * it from the stack and puts the card into its owner's exile. This is **not** a counter: the
 * spell is exiled even if it can't be countered, and no "spell was countered" trigger fires —
 * but it still fails to resolve because it left the stack. When [ExileTargetSpellEffect.makePlotted]
 * is set, the exiled card becomes plotted for its owner (free cast on a later turn). When
 * [ExileTargetSpellEffect.linkToSource] is set, the exiled card is recorded in the source's
 * linked-exile pile so a later ability of that source can refer to it (Spell Queller).
 *
 * If the target is no longer on the stack at resolution (it already left), the effect fizzles
 * silently rather than erroring.
 */
class ExileTargetSpellExecutor(
    private val counterer: SpellCounterer,
    private val amounts: DynamicAmountEvaluator
) : EffectExecutor<ExileTargetSpellEffect> {

    override val effectType: KClass<ExileTargetSpellEffect> = ExileTargetSpellEffect::class

    override fun execute(
        state: GameState,
        effect: ExileTargetSpellEffect,
        context: EffectContext
    ): EffectResult {
        val spellId = when (effect.spell) {
            CounterTargetSource.Chosen -> (context.targets.firstOrNull() as? ChosenTarget.Spell)?.spellEntityId
            CounterTargetSource.TriggeringEntity -> context.triggeringEntityId
            // Both rejected by ExileTargetSpellEffect's init.
            is CounterTargetSource.EachOnStack, CounterTargetSource.TargetingSource -> null
        } ?: return EffectResult.success(state)
        if (spellId !in state.stack) return EffectResult.success(state)

        val exiled = EffectResult.from(
            counterer.exileSpell(
                state,
                spellId,
                makePlotted = effect.makePlotted,
                fixedAlternativeManaCost = effect.fixedAlternativeManaCost,
                linkToSourceId = if (effect.linkToSource) context.sourceId else null
            )
        )
        effect.delayCounters?.let { amount ->
            val original = state.getEntity(spellId) ?: return exiled
            if (original.isCopyOfSpell()) return exiled
            val card = original.get<CardComponent>() ?: return exiled
            val spell = original.get<SpellOnStackComponent>() ?: return exiled
            val ref = exiled.state.objectRef(spellId) ?: return exiled
            if (spellId !in exiled.state.getExile(card.ownerId ?: spell.casterId)) return exiled
            val count = amounts.evaluate(state, amount, context)
            val held = HeldSpell(ref, card, spell, original.get<TargetsComponent>())
            val watcher = DelayedTriggeredAbility(
                id = "delayed-spell-$spellId-${ref.generation}",
                effect = ResumeDelayedSpellEffect,
                fireAtStep = Step.UPKEEP,
                fireOnPlayerId = spell.casterId,
                repeatAtEachMatchingStep = true,
                sourceId = context.sourceId ?: spellId,
                sourceName = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name } ?: card.name,
                controllerId = context.controllerId,
                expiry = DelayedTriggerExpiry.Never,
                heldSpell = held,
                carriedCollections = mapOf(HELD to listOf(CapturedObjectBinding(spellId, ref)))
            )
            val waiting = exiled.state.updateEntity(spellId) {
                it.with(CountersComponent().withAdded(CounterType.DELAY, count))
            }
            return EffectResult.success(
                waiting.copy(delayedTriggers = waiting.delayedTriggers + watcher),
                exiled.events + CountersAddedEvent(spellId, CounterType.DELAY, count, card.name)
            )
        }
        // CR 701.65b: airbending a spell fires "whenever you airbend" — but only once the spell is
        // actually exiled (the early returns above already skip a target that left the stack).
        if (!effect.emitAirbend || exiled.outcome !is Outcome.Done) return exiled
        val (bendState, bendEvent) = BendEvents.record(exiled.state, context.controllerId, BendType.AIR)
        return exiled.copy(state = bendState, events = exiled.events + bendEvent)
    }
}

private const val HELD = "heldSpell"

/** A countered upkeep ability leaves the watcher and its original choices intact. */
class ResumeDelayedSpellExecutor(
    private val cardRegistry: CardRegistry
) : EffectExecutor<ResumeDelayedSpellEffect> {
    override val effectType = ResumeDelayedSpellEffect::class

    override fun execute(state: GameState, effect: ResumeDelayedSpellEffect, context: EffectContext): EffectResult {
        val id = context.pipeline.storedCollections[HELD]?.singleOrNull() ?: return EffectResult.success(state)
        val ref = state.objectRef(id) ?: return EffectResult.success(state)
        val watcher = state.delayedTriggers.firstOrNull { it.heldSpell?.exiled == ref } ?: return EffectResult.success(state)
        val held = watcher.heldSpell ?: return EffectResult.success(state)
        val card = held.card
        val owner = card.ownerId ?: held.announcement.casterId
        if (id !in state.getExile(owner)) return EffectResult.success(state)
        val events = mutableListOf<GameEvent>()
        val counters = state.getEntity(id)?.get<CountersComponent>() ?: CountersComponent()
        val count = counters.getCount(CounterType.DELAY)
        if (count > 0) events += CountersRemovedEvent(id, CounterType.DELAY, 1, card.name, remainingCount = count - 1)
        if (count > 1) {
            return EffectResult.success(state.updateEntity(id) {
                it.with(counters.withRemoved(CounterType.DELAY, 1))
            }, events)
        }
        // No cast action, cost payment, retargeting, or SpellCastEvent (CR 707.10).
        val resumed = state.copy(delayedTriggers = state.delayedTriggers - watcher)
            .removeFromZone(ZoneKey(owner, Zone.EXILE), id)
            .pushToStack(id)
            .updateEntity(id) { container ->
                val base = container.without<CountersComponent>().with(card)
                // Copy the face-down spell's characteristics, not its face-down status.
                // The real card must still regain its printed identity when it leaves.
                val restored = if (held.announcement.castFaceDown) {
                    val copy = checkNotNull(base.with(FaceDownComponent).copiableCardComponent())
                    base.with(copy).withIntrinsicComponentsOf(copy, cardRegistry)
                        .with(CopyOfComponent(card.cardDefinitionId, copy.cardDefinitionId, card))
                        .with(held.announcement.copy(castFaceDown = false, turnsFaceUpInstead = false))
                } else base.with(held.announcement)
                held.targets?.let { restored.with(it) } ?: restored
            }
        events += ZoneChangeEvent(id, card.name, Zone.EXILE, Zone.STACK, owner,
            oldObject = ref, newObject = resumed.objectRef(id))
        return EffectResult.success(resumed, events)
    }
}
