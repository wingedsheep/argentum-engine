package com.wingedsheep.engine.handlers.effects.permanent.attachments

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.scripting.effects.AttachEquipmentEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import kotlin.reflect.KClass

/**
 * Executor for AttachEquipmentEffect.
 * Attaches the source, an Equipment or an Aura, to a target creature, detaching from the previous creature if any.
 *
 * Moving an Equipment onto a *new* host makes it become unattached from the old one first
 * (CR 701.3d), so this reports a PermanentUnattachedEvent — that is how Stitcher's Graft's
 * "sacrifice that permanent" fires when you equip it away — followed by a PermanentAttachedEvent
 * (CR 603.2f). Re-affirming the same host emits nothing. See [AttachmentMover.attach].
 *
 * An Aura moves only onto something it could enchant (CR 701.3b); otherwise it stays where it is.
 *
 * An Equipment whose own "can be attached only to …" restriction rules the target out doesn't move
 * (CR 701.3b) — the equip ability still targets any creature you control, it just does nothing.
 */
class AttachEquipmentExecutor(
    private val predicateEvaluator: PredicateEvaluator,
    private val cardRegistry: CardRegistry
) : EffectExecutor<AttachEquipmentEffect> {

    override val effectType: KClass<AttachEquipmentEffect> = AttachEquipmentEffect::class

    override fun execute(
        state: GameState,
        effect: AttachEquipmentEffect,
        context: EffectContext
    ): EffectResult {
        val equipmentId = context.sourceId
            ?: return EffectResult.error(state, "No source for attach equipment")
        // A source that left in response has nothing to attach; it isn't a permanent any more.
        if (context.sourceReferenceLost || equipmentId !in state.getBattlefield()) return EffectResult.success(state)

        val targetId = context.resolveTarget(effect.target, state)
            ?: return EffectResult.error(state, "No valid target for attach equipment")

        // Target legality already checks the equip variant's host type (including equip
        // planeswalker). A non-targeted move must check the host and protection here, and so must
        // any move of an Aura: its target says nothing about what the Aura can enchant.
        val targeted = effect.target is EffectTarget.BoundVariable || effect.target is EffectTarget.ContextTarget
        val legal = when {
            targeted && !state.projectedState.hasSubtype(equipmentId, "Aura") ->
                AttachmentMover.equipRestrictionAllows(state, predicateEvaluator, cardRegistry, equipmentId, targetId)
            else -> AttachmentMover.canAttach(state, predicateEvaluator, cardRegistry, equipmentId, targetId)
        }
        if (!legal) return EffectResult.success(state)
        val (newState, events) = AttachmentMover.attach(state, equipmentId, targetId, context.controllerId)
        return EffectResult.success(newState, events)
    }
}
