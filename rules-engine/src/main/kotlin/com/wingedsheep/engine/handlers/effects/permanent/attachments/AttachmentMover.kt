package com.wingedsheep.engine.handlers.effects.permanent.attachments

import com.wingedsheep.engine.state.components.identity.withTextChangesOf
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.PermanentAttachedEvent
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.mechanics.layers.Layer
import com.wingedsheep.engine.mechanics.layers.LayerTimestamps
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.layers.addFloatingEffect
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.ZoneMovementUtils
import com.wingedsheep.engine.handlers.predicates.EnchantRestriction
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EquipmentAttachRestriction

/**
 * The one "attach an Aura or Equipment that is already on the battlefield to another host" operation
 * (CR 701.3a), shared by every effect that moves an attachment between hosts.
 */
object AttachmentMover {

    /**
     * Whether the Aura/Equipment [attachmentId] on the battlefield could legally be attached to the
     * permanent [hostId] (CR 701.3a). An Aura must satisfy its printed enchant restriction — "you"
     * meaning the Aura's controller — and the host mustn't have protection from one of its colors
     * (CR 702.16c); an Aura that is also a creature can't enchant anything and can't enchant itself
     * (CR 303.4d). An Equipment can only equip a creature (CR 301.5), not while it is itself a
     * creature without reconfigure (CR 301.5c), not a creature with protection from one of its
     * colors (CR 702.16d), and not one its own [EquipmentAttachRestriction] rules out. A Fortification
     * can only fortify a land, and not while it is itself a creature (CR 301.6). Anything else
     * can't be attached at all (CR 701.3b). A host off the battlefield is a card, which
     * only an Aura whose enchant ability names cards in that zone can enchant (CR 702.5a;
     * Spellweaver Volute). Reads the projected state so layer-4 type and control changes are seen.
     */
    fun canAttach(
        state: GameState,
        predicateEvaluator: PredicateEvaluator,
        cardRegistry: CardRegistry,
        attachmentId: EntityId,
        hostId: EntityId
    ): Boolean {
        if (attachmentId == hostId) return false
        val battlefield = state.getBattlefield()
        if (attachmentId !in battlefield) return false
        // EnchantRestriction checks player protection and enchant player/opponent separately.
        val hostZone = if (hostId in state.activePlayers) Zone.BATTLEFIELD
            else EnchantRestriction.zoneOf(state, hostId) ?: return false
        val card = state.getEntity(attachmentId)?.get<CardComponent>() ?: return false
        val projected = state.projectedState
        if (projected.isBattle(attachmentId)) return false
        if (hostZone != Zone.BATTLEFIELD && !projected.hasSubtype(attachmentId, "Aura")) return false
        return when {
            projected.hasSubtype(attachmentId, "Aura") -> {
                if (projected.isCreature(attachmentId)) return false
                val controllerId = projected.getController(attachmentId) ?: return false
                EnchantRestriction.couldAttach(
                    state, projected, predicateEvaluator, cardRegistry, attachmentId, card, hostId, controllerId, hostZone
                )
            }
            projected.hasSubtype(attachmentId, "Equipment") ->
                projected.isCreature(hostId) &&
                    !EnchantRestriction.hostProtectedFromAttachment(
                        state, projected, attachmentId, card, hostId
                    ) &&
                    equipRestrictionAllows(state, predicateEvaluator, cardRegistry, attachmentId, hostId)
            // CR 301.6: a Fortification can be attached only to a land, and one that's also a
            // creature can't fortify a land; otherwise rules 301.5a–f apply as for Equipment.
            projected.hasSubtype(attachmentId, "Fortification") ->
                projected.hasType(hostId, "LAND") &&
                    !projected.isCreature(attachmentId) &&
                    !EnchantRestriction.hostProtectedFromAttachment(
                        state, projected, attachmentId, card, hostId
                    )
            else -> false
        }
    }

    /**
     * Whether the Aura, Equipment or Fortification *card* [cardId] could be attached to [hostId] as
     * it is put onto the battlefield — "put … onto the battlefield attached to it", or "an Aura or
     * Equipment card that could be attached to it". The card isn't on the battlefield yet, so its
     * own characteristics are its card's, and "you" in its restrictions is [controllerId], the
     * player who would control it. An Aura asks [EnchantRestriction.couldAttach]; an Equipment needs
     * a creature host (CR 301.5) and can't be a creature card itself (CR 301.5c); a Fortification
     * needs a land host and can't be a creature card (CR 301.6); and neither can enter attached to a
     * permanent with protection from it (CR 702.16c/d) or one its own [EquipmentAttachRestriction]
     * rules out. Anything else can't be attached. Doesn't ask whether [hostId] is on the
     * battlefield — callers that move the card check that themselves.
     */
    fun couldAttachCard(
        state: GameState,
        predicateEvaluator: PredicateEvaluator,
        cardRegistry: CardRegistry,
        cardId: EntityId,
        card: CardComponent,
        hostId: EntityId,
        controllerId: EntityId
    ): Boolean {
        if (cardId == hostId) return false
        val projected = state.projectedState
        val typeLine = card.typeLine
        return when {
            typeLine.isAura -> !typeLine.isCreature && EnchantRestriction.couldAttach(
                state, projected, predicateEvaluator, cardRegistry, cardId, card, hostId, controllerId
            )
            typeLine.isEquipment ->
                projected.isCreature(hostId) && !typeLine.isCreature &&
                    !EnchantRestriction.hostProtectedFromAttachment(state, projected, cardId, card, hostId) &&
                    equipRestrictionAllows(state, predicateEvaluator, cardRegistry, cardId, hostId, controllerId)
            typeLine.isFortification ->
                projected.hasType(hostId, "LAND") && !typeLine.isCreature &&
                    !EnchantRestriction.hostProtectedFromAttachment(state, projected, cardId, card, hostId)
            else -> false
        }
    }

    /**
     * Whether the host allows Equipment and [equipmentId]'s "can be attached only to …" restrictions
     * ([EquipmentAttachRestriction]) admit [hostId]. A face-down Equipment or one that has lost all
     * abilities has no restrictions of its own, but the host may still forbid it.
     * The host is matched on the projected state with the Equipment as predicate source and its
     * controller as "you" — or [controllerId], for an Equipment card that isn't on the battlefield
     * yet ([couldAttachCard]). Shared by [canAttach], [couldAttachCard], the equip ability's
     * resolution and the CR 704.5n state-based action, so they can't disagree about a host.
     */
    fun equipRestrictionAllows(
        state: GameState,
        predicateEvaluator: PredicateEvaluator,
        cardRegistry: CardRegistry,
        equipmentId: EntityId,
        hostId: EntityId,
        controllerId: EntityId? = null
    ): Boolean {
        val projected = state.projectedState
        if (equipmentId == hostId) return false
        if (projected.isCreature(equipmentId) && !projected.hasKeyword(equipmentId, Keyword.RECONFIGURE)) return false
        if (projected.hasKeyword(hostId, AbilityFlag.CANT_BE_EQUIPPED)) return false
        val container = state.getEntity(equipmentId) ?: return true
        if (container.has<FaceDownComponent>()) return true
        if (projected.hasLostAllAbilities(equipmentId)) return true
        val card = container.get<CardComponent>() ?: return true
        val restrictions = cardRegistry.getCard(card.cardDefinitionId)?.staticAbilities
            ?.withTextChangesOf(state, equipmentId)
            ?.filterIsInstance<EquipmentAttachRestriction>()
            .orEmpty()
        if (restrictions.isEmpty()) return true
        val you = projected.getController(equipmentId) ?: controllerId ?: return false
        val context = PredicateContext(controllerId = you, sourceId = equipmentId)
        return restrictions.all { predicateEvaluator.matches(state, projected, hostId, it.filter, context) }
    }

    /**
     * Attach [attachmentId] to [hostId], moving it off its current host first. Moving onto a *new*
     * host makes it become unattached from the old one (CR 701.3d), reported through
     * [ZoneMovementUtils.unattachEmittingEvent], and then attached — a [PermanentAttachedEvent] — so
     * "becomes unattached" and "becomes attached" triggers both see the move. Re-attaching to the host
     * it is already on does nothing (CR 701.3b) and emits nothing. Legality is the caller's question:
     * check [canAttach] first where the rules require it.
     */
    fun attach(
        state: GameState,
        attachmentId: EntityId,
        hostId: EntityId,
        fallbackControllerId: EntityId
    ): Pair<GameState, List<GameEvent>> {
        val currentHost = state.getEntity(attachmentId)?.get<AttachedToComponent>()?.targetId
        if (currentHost == hostId) return state to emptyList()

        val events = mutableListOf<GameEvent>()
        var newState = state
        if (currentHost != null) {
            val (detached, unattachEvents) = ZoneMovementUtils.unattachEmittingEvent(newState, attachmentId)
            newState = detached
            events += unattachEvents
            // Becoming unattached ends bestow immediately; the resulting creature cannot be
            // attached to the new host by this same instruction.
            if (state.getEntity(attachmentId)?.has<com.wingedsheep.engine.mechanics.BestowedComponent>() == true) {
                return newState to events
            }
        }

        // Read before the attach: whether this is an Equipment with reconfigure going onto a creature.
        val reconfigures = reconfiguresOnto(state, attachmentId, hostId)

        newState = newState.updateEntity(attachmentId) { it.with(AttachedToComponent(hostId)) }
        // CR 613.7e — an Aura or Equipment gets a new timestamp each time it becomes attached.
        newState = LayerTimestamps.renew(newState, attachmentId)
        newState = newState.updateEntity(hostId) { container ->
            val existing = container.get<AttachmentsComponent>()?.attachedIds ?: emptyList()
            container.with(AttachmentsComponent(existing + attachmentId))
        }
        if (reconfigures) {
            newState = stopBeingACreatureWhileAttached(newState, attachmentId, hostId, fallbackControllerId)
        }

        // An as-attached choice belongs to the move, before state-based checks and
        // trigger processing. Reaffirming the current host already returned above.
        val riders = state.activeReplacementSource(attachmentId)?.replacementEffects.orEmpty()
            .filterIsInstance<com.wingedsheep.sdk.scripting.OnEnterRun>()
            .filter { it.appliesTo is com.wingedsheep.sdk.scripting.EventPattern.BecomesAttachedEvent }
            .map {
                com.wingedsheep.engine.replacement.PendingReplacementRider(
                    effect = it.effect,
                    hostId = attachmentId,
                    controllerId = state.projectedState.getController(attachmentId) ?: fallbackControllerId,
                    subjectId = hostId,
                    asAttachedSource = newState.objectRef(attachmentId),
                )
            }
        if (riders.isNotEmpty()) {
            newState = newState.copy(pendingReplacementRiders = newState.pendingReplacementRiders + riders)
        }
        val container = newState.getEntity(attachmentId)
        events += PermanentAttachedEvent(
            attachmentId = attachmentId,
            attachmentName = container?.get<CardComponent>()?.name ?: "",
            attachedToId = hostId,
            controllerId = container?.get<ControllerComponent>()?.playerId ?: fallbackControllerId,
        )
        return newState to events
    }

    /**
     * Whether attaching [attachmentId] to [hostId] is attaching an Equipment with reconfigure to a
     * creature — the event CR 702.151b keys off. Any attach counts, not just the reconfigure ability
     * (ruling: Brass Squire attaching it works the same way). Reads the projected state, so a granted
     * or lost reconfigure and a host that has stopped being a creature are both seen.
     */
    private fun reconfiguresOnto(state: GameState, attachmentId: EntityId, hostId: EntityId): Boolean {
        val projected = state.projectedState
        return projected.hasSubtype(attachmentId, "Equipment") &&
            projected.hasKeyword(attachmentId, Keyword.RECONFIGURE) &&
            projected.isCreature(hostId)
    }

    /**
     * CR 702.151b: "Attaching an Equipment with reconfigure to another creature causes the Equipment
     * to stop being a creature until it becomes unattached from that creature." A layer-4 floating
     * effect created by the attaching itself — not a static ability of the Equipment — so it keeps
     * applying if the Equipment loses its abilities while attached (ruling). Its source is the host
     * and its duration [Duration.WhileAffectedAttachedToSource], so it ends the moment the Equipment
     * comes off that creature, however that happens. Losing the creature type takes the Equipment's
     * creature subtypes with it (CR 205.1a; handled by the projector).
     */
    private fun stopBeingACreatureWhileAttached(
        state: GameState,
        attachmentId: EntityId,
        hostId: EntityId,
        fallbackControllerId: EntityId
    ): GameState {
        val ticked = state.tick()
        val controllerId = state.projectedState.getController(attachmentId) ?: fallbackControllerId
        return ticked.addFloatingEffect(
            layer = Layer.TYPE,
            modification = SerializableModification.RemoveType("CREATURE"),
            affectedEntities = setOf(attachmentId),
            duration = Duration.WhileAffectedAttachedToSource,
            context = EffectContext(sourceId = hostId, controllerId = controllerId),
            timestamp = ticked.timestamp
        )
    }
}
