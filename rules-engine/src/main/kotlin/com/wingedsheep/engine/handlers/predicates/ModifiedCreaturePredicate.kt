package com.wingedsheep.engine.handlers.predicates

import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.PhasedOutComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.model.EntityId

/**
 * Whether [entityId] is an Aura now, off the projection: a permanent can become one (the Licids) or
 * stop being one. Only visible attachments can fall back to their printed type line.
 */
fun isAura(state: GameState, projected: ProjectedState, entityId: EntityId): Boolean =
    if (projected.getProjectedValues(entityId) != null) projected.hasSubtype(entityId, Subtype.AURA.value)
    else isUnprojectedAura(state, entityId)

/** Phased-out Auras remain in the attachment index but don't enchant their hosts until they phase in. */
internal fun isUnprojectedAura(state: GameState, entityId: EntityId): Boolean {
    val attachment = state.getEntity(entityId) ?: return false
    return !attachment.has<PhasedOutComponent>() && attachment.get<CardComponent>()?.typeLine?.isAura == true
}

/** [isModified] over a finished projection. */
fun isModified(state: GameState, projected: ProjectedState, entityId: EntityId): Boolean =
    isModified(state, entityId, { isAura(state, projected, it) }) { projected.getController(it) }

/**
 * Modified (CR 700.9): the permanent has a counter on it, is equipped, or is enchanted by an Aura
 * *controlled by that permanent's controller* — an opponent's Aura on your creature doesn't count.
 * [isAura] and [controllerOf] resolve Aura-ness (Layer 4) and control through the caller's
 * projection, so a creature that became an Aura counts and a stolen Aura or
 * creature is judged by who controls it now.
 */
fun isModified(
    state: GameState,
    entityId: EntityId,
    isAura: (EntityId) -> Boolean,
    controllerOf: (EntityId) -> EntityId?,
): Boolean {
    val container = state.getEntity(entityId) ?: return false
    if (container.get<CountersComponent>()?.counters?.values?.any { it > 0 } == true) return true
    val attachments = container.get<AttachmentsComponent>() ?: return false
    return attachments.attachedIds.any { attachId ->
        when {
            state.getEntity(attachId)?.get<CardComponent>()?.typeLine?.isEquipment == true -> true
            isAura(attachId) -> {
                val hostController = controllerOf(entityId)
                hostController != null && controllerOf(attachId) == hostController
            }
            else -> false
        }
    }
}
