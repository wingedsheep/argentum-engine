package com.wingedsheep.engine.handlers.effects.permanent.abilities

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.mechanics.layers.isSourceKeyed
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.engine.event.GrantedActivatedAbility
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.legality.LegalityKernel
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ObjectRef
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.GrantActivatedAbilityEffect
import kotlin.reflect.KClass

/**
 * Executor for GrantActivatedAbilityEffect.
 * "Target [permanent] gains '[activated ability]' until end of turn"
 *
 * Adds the activated ability to GameState.grantedActivatedAbilities,
 * where GameSession will find it when computing legal actions and
 * ActivateAbilityHandler will find it when validating activations.
 *
 * Target-general: the grant works on any battlefield permanent, not just creatures
 * (e.g. Glorious Sunrise grants a land "{T}: Add {G}{G}{G}"). The type of a valid
 * target is already constrained by the effect's [GrantActivatedAbilityEffect.target]
 * requirement, so the executor only verifies the resolved target is a permanent on the
 * battlefield or a permanent spell on the stack ([ObjectGrantTarget]) — or, for an ability
 * activatable from exile, a card in exile.
 */
class GrantActivatedAbilityExecutor : EffectExecutor<GrantActivatedAbilityEffect> {

    override val effectType: KClass<GrantActivatedAbilityEffect> =
        GrantActivatedAbilityEffect::class

    override fun execute(
        state: GameState,
        effect: GrantActivatedAbilityEffect,
        context: EffectContext
    ): EffectResult {
        // A "for as long as …" that is over before it begins does nothing (CR 611.2b).
        if (context.sourceReferenceLost && effect.duration.isSourceKeyed()) return EffectResult.success(state)
        val targetId = context.resolveTarget(effect.target, state)
            ?: return EffectResult.error(state, "No valid target for activated ability grant")

        // Verify target exists and is a permanent or a permanent spell.
        val targetContainer = state.getEntity(targetId)
            ?: return EffectResult.error(state, "Target no longer exists")
        targetContainer.get<CardComponent>()
            ?: return EffectResult.error(state, "Target is not a card")
        // A card in exile can receive an ability that functions there ("Activate only if this
        // card is exiled") — a battlefield-only ability on an exiled card would be dead text.
        val allowExiledCard = effect.ability.activateFromZone == Zone.EXILE
        val graveyardAbility = effect.ability.activateFromZone == Zone.GRAVEYARD &&
            state.turnOrder.any { targetId in state.getGraveyard(it) }
        if (!graveyardAbility && !ObjectGrantTarget.canReceive(state, targetId, allowExiledCard)) {
            return EffectResult.error(state, ObjectGrantTarget.NOT_A_PERMANENT_OR_PERMANENT_SPELL)
        }

        return grant(state, targetId, effect, context)
    }

    /** Also used for an entering object, before it necessarily appears in the battlefield zone. */
    internal fun grant(
        state: GameState,
        targetId: EntityId,
        effect: GrantActivatedAbilityEffect,
        context: EffectContext
    ): EffectResult {
        val activator = effect.restrictActivationTo?.let {
            context.resolvePlayerTarget(it, state) ?: return EffectResult.success(state)
        }
        val grant = GrantedActivatedAbility(
            restrictedActivatorId = activator,
            entityId = targetId,
            ability = effect.ability.ownInstance(state),
            duration = effect.duration,
            sourceId = context.sourceId,
            sourceObject = exiledSourceObject(state, effect, context),
            controllerId = context.effectControllerId ?: context.controllerId,
            timestamp = state.timestamp
        )

        val newState = state.copy(
            grantedActivatedAbilities = state.grantedActivatedAbilities + grant
        ).tick()

        return EffectResult.success(newState)
    }

    /**
     * Two grants of an ability with an activation limit are two abilities, each with its own limit (two
     * Touches of Vitae), but the limit is counted per ability id, so this grant gets an id of its own.
     */
    private fun ActivatedAbility.ownInstance(state: GameState): ActivatedAbility =
        if (!LegalityKernel.hasActivationCountLimit(this)) this else copy(id = AbilityId("${id.value}@${state.timestamp}"))

    /**
     * For [Duration.UntilSourceCastFromExile], the source card's current exile object — the one
     * whose cast ends the grant (see `SpellCaster`). Null when the source is not in exile right now:
     * "this card" can then never be cast from exile as the object the effect names, so the grant
     * lasts indefinitely (CR 400.7).
     */
    private fun exiledSourceObject(
        state: GameState,
        effect: GrantActivatedAbilityEffect,
        context: EffectContext
    ): ObjectRef? {
        if (effect.duration != Duration.UntilSourceCastFromExile) return null
        val sourceId = context.sourceId ?: return null
        val inExile = state.turnOrder.any { sourceId in state.getExile(it) }
        return if (inExile) state.objectRef(sourceId) else null
    }
}
