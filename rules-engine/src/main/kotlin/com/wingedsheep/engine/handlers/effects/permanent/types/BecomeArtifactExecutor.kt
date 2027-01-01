package com.wingedsheep.engine.handlers.effects.permanent.types

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.StaticAbilityGrantedEvent
import com.wingedsheep.engine.event.GrantedActivatedAbility
import com.wingedsheep.engine.event.GrantedStaticAbility
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.mechanics.layers.Layer
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.layers.addFloatingEffect
import com.wingedsheep.engine.mechanics.layers.isSourceKeyed
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.scripting.effects.BecomeArtifactEffect
import kotlin.reflect.KClass

/**
 * Executor for [BecomeArtifactEffect].
 *
 * Turns a permanent into an artifact (e.g. a Treasure) by stacking floating continuous effects
 * keyed to that entity, mirroring [BecomeCreatureExecutor]:
 *  - Layer 4 (TYPE): SetCardTypes (replace all card types) + SetAllSubtypes (replace all subtypes)
 *  - Layer 5 (COLOR): ChangeColor when [BecomeArtifactEffect.colors] is non-null
 *  - Layer 6 (ABILITY): RemoveAllAbilities when [BecomeArtifactEffect.loseAllAbilities]
 *
 * The optional [BecomeArtifactEffect.grantedAbility] is recorded in
 * [GameState.grantedActivatedAbilities] (NOT as a floating projection effect) with the wipe's own
 * timestamp, so it survives this Layer 6 "lose all abilities" but not a later one (CR 613.7). That's how Vraska, the
 * Silencer's returned card is a bare Treasure whose only functional ability is the granted sac-for-
 * mana ability.
 *
 * [BecomeArtifactEffect.grantedStaticAbilities] are recorded in [GameState.grantedStaticAbilities]
 * dated after the wipe, whoever did the transforming: The Irencrag gains "Equipped creature gets
 * +3/+3" while losing its printed mana ability.
 */
class BecomeArtifactExecutor : EffectExecutor<BecomeArtifactEffect> {

    override val effectType: KClass<BecomeArtifactEffect> = BecomeArtifactEffect::class

    override fun execute(
        state: GameState,
        effect: BecomeArtifactEffect,
        context: EffectContext
    ): EffectResult {
        val targetId = context.resolveTarget(effect.target)
            ?: return EffectResult.success(state)

        // A "for as long as …" that is over before it begins does nothing (CR 611.2b).
        if (context.sourceReferenceLost && effect.duration.isSourceKeyed()) return EffectResult.success(state)

        // The permanent must still be on the battlefield to be transformed.
        if (targetId !in state.getBattlefield()) {
            return EffectResult.success(state)
        }

        val affectedEntities = setOf(targetId)
        var newState = state

        // Layer 3 (TEXT): overwrite the name (CR 612.8 — "loses any names it had and has only the
        // specified name"). Applied before the type/color layers, matching TransformPermanent.
        effect.name?.let { newName ->
            newState = newState.addFloatingEffect(
                layer = Layer.TEXT,
                modification = SerializableModification.SetName(newName),
                affectedEntities = affectedEntities,
                duration = effect.duration,
                context = context
            )
        }

        // Layer 4 (TYPE): set card types, replacing all existing ones ("loses all other card types").
        // Skipped when cardTypes is null — the permanent keeps its existing card types (Ultima's
        // blighted land stays a land and keeps any other card types; only its subtypes are stripped).
        effect.cardTypes?.let { cardTypes ->
            newState = newState.addFloatingEffect(
                layer = Layer.TYPE,
                modification = SerializableModification.SetCardTypes(cardTypes),
                affectedEntities = affectedEntities,
                duration = effect.duration,
                context = context
            )
        }

        // Layer 4 (TYPE): set subtypes, replacing all existing ones (e.g. "Treasure").
        // Skipped when subtypes is null — the permanent keeps its existing subtypes, the sibling of
        // the cardTypes skip above. A rename-or-grant transform (Tenth District Hero becoming
        // "Mileva, the Stalwart") must not strip the creature types it already has, and an empty
        // set already means "lose all subtypes", so the two readings need separate spellings.
        effect.subtypes?.let { subtypes ->
            newState = newState.addFloatingEffect(
                layer = Layer.TYPE,
                modification = SerializableModification.SetAllSubtypes(subtypes),
                affectedEntities = affectedEntities,
                duration = effect.duration,
                context = context
            )
        }

        // Layer 5 (COLOR): set colors (emptySet = colorless).
        effect.colors?.let { colors ->
            newState = newState.addFloatingEffect(
                layer = Layer.COLOR,
                modification = SerializableModification.ChangeColor(colors.map { it.name }.toSet()),
                affectedEntities = affectedEntities,
                duration = effect.duration,
                context = context
            )
        }

        // Layer 6 (ABILITY): lose all other abilities.
        if (effect.loseAllAbilities) {
            newState = newState.addFloatingEffect(
                layer = Layer.ABILITY,
                modification = SerializableModification.RemoveAllAbilities,
                affectedEntities = affectedEntities,
                duration = effect.duration,
                context = context
            )
        }

        // Grant the single activated ability (same timestamp as the wipe above, which it survives).
        effect.grantedAbility?.let { ability ->
            newState = newState.copy(
                grantedActivatedAbilities = newState.grantedActivatedAbilities +
                    GrantedActivatedAbility(
                        entityId = targetId,
                        ability = ability,
                        duration = effect.duration,
                        sourceId = context.sourceId,
                        controllerId = context.effectControllerId ?: context.controllerId,
                        timestamp = newState.timestamp
                    )
            ).tick()
        }

        // Granted statics are gained after the wipe above, so they survive it (CR 613.7a), and end
        // with [duration], like any other static ability a permanent is given.
        newState = newState.tick()
        val gainedAt = newState.timestamp
        newState = newState.copy(
            grantedStaticAbilities = newState.grantedStaticAbilities + effect.grantedStaticAbilities.map { ability ->
                GrantedStaticAbility(
                    entityId = targetId,
                    ability = ability,
                    duration = effect.duration,
                    sourceId = context.sourceId,
                    controllerId = context.controllerId,
                    layerTimestamp = gainedAt
                )
            }
        ).tick()

        return EffectResult.success(newState, effect.grantedStaticAbilities.map { StaticAbilityGrantedEvent(targetId) })
    }
}
