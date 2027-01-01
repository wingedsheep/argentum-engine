package com.wingedsheep.engine.handlers.effects.permanent.control

import com.wingedsheep.engine.core.ControlChangedEvent
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.GainControlEffect
import kotlin.reflect.KClass

/**
 * Executor for GainControlEffect.
 *
 * Gains control of target permanent — or target spell on the stack — for the controller of the
 * spell/ability.
 */
class GainControlExecutor : EffectExecutor<GainControlEffect> {

    override val effectType: KClass<GainControlEffect> = GainControlEffect::class

    override fun execute(
        state: GameState,
        effect: GainControlEffect,
        context: EffectContext
    ): EffectResult {
        // Use the state-aware overload so attachment-relative targets (e.g.
        // EnchantedPermanent for an aura on a land) resolve via AttachedToComponent.
        val targetId = context.resolveTarget(effect.target, state)
            ?: return EffectResult.error(state, "No valid target for control change")

        val targetContainer = state.getEntity(targetId)
            ?: return EffectResult.error(state, "Target permanent no longer exists")

        val cardComponent = targetContainer.get<CardComponent>()
            ?: return EffectResult.error(state, "Target is not a card")

        targetContainer.get<SpellOnStackComponent>()?.let { spell ->
            return gainControlOfSpell(state, targetId, spell, cardComponent, context.controllerId)
        }

        // "for as long as that Aura is attached to it" (Eriette): the control effect's duration
        // tracks the *attachment* (the Aura/Equipment), not the card whose ability granted control.
        // Source the floating effect from the triggering attachment so
        // [Duration.WhileSourceAttachedToAffected] reads the right attachment's AttachedToComponent.
        val floatingContext =
            if (effect.duration == Duration.WhileSourceAttachedToAffected) {
                context.copy(sourceId = context.triggeringEntityId ?: context.sourceId)
            } else context

        return gainControlOfPermanent(state, targetId, context.controllerId, effect.duration, floatingContext)
    }

    /**
     * "Gain control of target spell" (Invert Polarity). A spell's controller is not a layer
     * characteristic — continuous effects never touch objects on the stack — so the change is a
     * direct rewrite of the stack object: [SpellOnStackComponent.casterId] is what every
     * resolution, targeting and "you" read uses as the spell's controller (copies, which are
     * never cast, already store their controller there). It lasts until the spell leaves the
     * stack, so [GainControlEffect.duration] has nothing to bound; a resolving permanent spell
     * enters under the new controller because permanent entry reads the same field.
     */
    private fun gainControlOfSpell(
        state: GameState,
        spellId: EntityId,
        spell: SpellOnStackComponent,
        cardComponent: CardComponent,
        newControllerId: EntityId
    ): EffectResult {
        val oldControllerId = spell.casterId
        if (oldControllerId == newControllerId) return EffectResult.success(state)
        return EffectResult.success(
            setSpellController(state, spellId, spell, newControllerId),
            listOf(ControlChangedEvent(spellId, cardComponent.name, oldControllerId, newControllerId))
        )
    }

    companion object {
        /**
         * Rewrite a spell's controller on its stack object (no event — callers emit their own
         * [ControlChangedEvent]). Shared with [ExchangeControlExecutor]'s spell side.
         */
        fun setSpellController(
            state: GameState,
            spellId: EntityId,
            spell: SpellOnStackComponent,
            newControllerId: EntityId
        ): GameState = state.updateEntity(spellId) { container ->
            val updated = container.with(
                spell.copy(casterId = newControllerId, originalCasterId = spell.castBy)
            )
            if (updated.has<ControllerComponent>()) updated.with(ControllerComponent(newControllerId)) else updated
        }
    }
}
