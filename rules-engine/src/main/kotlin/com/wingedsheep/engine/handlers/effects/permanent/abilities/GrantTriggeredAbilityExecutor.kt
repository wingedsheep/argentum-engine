package com.wingedsheep.engine.handlers.effects.permanent.abilities

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.mechanics.layers.isSourceKeyed
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.engine.event.GrantedTriggeredAbility
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.scripting.effects.GrantTriggeredAbilityEffect
import kotlin.reflect.KClass

/**
 * Executor for GrantTriggeredAbilityEffect.
 * "Target creature gains '[triggered ability]' until end of turn"
 *
 * Adds the triggered ability to GameState.grantedTriggeredAbilities,
 * where TriggerDetector will find it when checking for triggers on
 * that entity. The target may also be a permanent spell on the stack ([ObjectGrantTarget]).
 */
class GrantTriggeredAbilityExecutor : EffectExecutor<GrantTriggeredAbilityEffect> {

    override val effectType: KClass<GrantTriggeredAbilityEffect> =
        GrantTriggeredAbilityEffect::class

    override fun execute(
        state: GameState,
        effect: GrantTriggeredAbilityEffect,
        context: EffectContext
    ): EffectResult {
        // A "for as long as …" that is over before it begins does nothing (CR 611.2b).
        if (context.sourceReferenceLost && effect.duration.isSourceKeyed()) return EffectResult.success(state)
        val targetId = context.resolveTarget(effect.target, state)
            ?: return EffectResult.error(state, "No valid target for triggered ability grant")

        val targetContainer = state.getEntity(targetId)
            ?: return EffectResult.error(state, "Target no longer exists")
        targetContainer.get<CardComponent>()
            ?: return EffectResult.error(state, "Target is not a card")
        if (!ObjectGrantTarget.canReceive(state, targetId, allowExiledCard = true)) {
            return EffectResult.error(state, ObjectGrantTarget.NOT_A_PERMANENT_OR_PERMANENT_SPELL)
        }
        // Deliberately *not* gated on the target being a creature. Nothing in the rules restricts
        // "gains '<triggered ability>'" to creatures, and the printed wording routinely names a
        // noncreature permanent — Down in the Valley's chapter II is "**This Saga** gains 'Landfall
        // — Whenever a land you control enters, create a 1/1 green Elf creature token.'" A
        // creature-only guard turned that into a silent no-op (the grant errored, the chapter
        // resolved, and no trigger ever fired). Whether a given effect may legally pick a
        // noncreature is the TargetRequirement's job, not this executor's.

        return grant(state, targetId, effect, context)
    }

    /** Also used for an entering object, before it necessarily appears in the battlefield zone. */
    internal fun grant(
        state: GameState,
        targetId: EntityId,
        effect: GrantTriggeredAbilityEffect,
        context: EffectContext
    ): EffectResult {
        // The printed ability ID is shared by copies of the same granting card. Other
        // triggers with the same event but a different effect still stack normally.
        if (effect.onlyIfAbsent && state.grantedTriggeredAbilities.any {
                it.entityId == targetId && it.ability.id == effect.ability.id
            }
        ) return EffectResult.success(state)

        // A spell granting an ability may already have left the stack when damage is dealt.
        // Capture the granting controller here, independently for every copy of the grant.
        val trigger = effect.ability.trigger as? com.wingedsheep.sdk.scripting.EventPattern.DealsDamageEvent
        val recipient = trigger?.recipient as? com.wingedsheep.sdk.scripting.events.Recipient.Player
        val granted = if (trigger != null && recipient != null &&
            recipient.player == com.wingedsheep.sdk.scripting.references.Player.ControllerOfGrantingSource
        ) {
            effect.ability.copy(trigger = trigger.copy(recipient = recipient.copy(fixedPlayer = context.controllerId)))
        } else effect.ability.remembering(effect.carryCollections, context)
        val grant = GrantedTriggeredAbility(
            entityId = targetId,
            ability = granted,
            duration = effect.duration,
            // Carried so a source-keyed "for as long as …" duration can be ended by
            // EndedDurationExpiryCheck. Unused by the affected-object-keyed durations
            // (WhileAffectedHasCounter — Makeshift Mannequin) and by EndOfTurn/Permanent.
            sourceId = context.sourceId,
            // Stamp, then tick, so an effect created later sorts after this one (CR 613.7).
            timestamp = state.timestamp,
            controllerId = context.effectControllerId ?: context.controllerId
        )

        val newState = state.copy(
            grantedTriggeredAbilities = state.grantedTriggeredAbilities + grant
        ).tick()

        return EffectResult.success(newState)
    }

    /** The ability with the granting resolution's [collections] written into its body, object by object. */
    private fun com.wingedsheep.sdk.scripting.TriggeredAbility.remembering(
        collections: List<String>, context: EffectContext
    ): com.wingedsheep.sdk.scripting.TriggeredAbility {
        if (collections.isEmpty()) return this
        val seeds = collections.flatMap { name ->
            context.pipeline.storedCollections[name].orEmpty().map { id ->
                com.wingedsheep.sdk.scripting.effects.GatherCardsEffect(
                    com.wingedsheep.sdk.scripting.effects.CardSource.Entity(
                        com.wingedsheep.sdk.scripting.targets.EffectTarget.SpecificEntity(id)
                    ), storeAs = name
                )
            }.take(1)
        }
        return copy(effect = com.wingedsheep.sdk.scripting.effects.CompositeEffect(seeds + effect))
    }
}
