package com.wingedsheep.engine.handlers.effects.permanent.attachments

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.scripting.effects.AttachEquipmentEffect
import kotlin.reflect.KClass

/**
 * Executor for AttachEquipmentEffect.
 * Attaches an equipment to a target creature, detaching from the previous creature if any.
 *
 * Moving an Equipment onto a *new* host makes it become unattached from the old one first
 * (CR 701.3d), so this reports a PermanentUnattachedEvent — that is how Stitcher's Graft's
 * "sacrifice that permanent" fires when you equip it away — followed by a PermanentAttachedEvent
 * (CR 603.2f). Re-affirming the same host emits nothing. See [AttachmentMover.attach].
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

        // A creature named by an enter trigger isn't a target. Check whether the source can
        // legally attach as the move resolves, including the Aura's enchant restriction.
        if (!AttachmentMover.canAttach(state, predicateEvaluator, cardRegistry, equipmentId, targetId)) {
            return EffectResult.success(state)
        }
        val (newState, events) = AttachmentMover.attach(state, equipmentId, targetId, context.controllerId)
        return EffectResult.success(newState, events)
    }
}
