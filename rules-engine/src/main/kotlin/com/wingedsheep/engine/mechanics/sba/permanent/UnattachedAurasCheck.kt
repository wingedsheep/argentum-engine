package com.wingedsheep.engine.mechanics.sba.permanent

import com.wingedsheep.engine.mechanics.targeting.TargetValidator
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.handlers.effects.ZoneMovementUtils.unattachEmittingEvent
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.handlers.effects.permanent.attachments.AttachmentMover
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.mechanics.sba.SbaOrder
import com.wingedsheep.engine.mechanics.sba.SbaZoneMovementHelper
import com.wingedsheep.engine.mechanics.sba.StateBasedActionCheck
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.AttachmentHostLeftComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.PlayerLeftGameComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.targets.TargetOpponent
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

/**
 * 704.5m - An Aura attached to an illegal object/player or not attached goes to graveyard.
 * 704.5n - An Equipment or Fortification attached to an illegal permanent becomes unattached
 *          but remains on the battlefield. This drives two Equipment cases below, both asked
 *          of the projected state (so layer-4 type-changing effects are seen):
 *            - The host stops being a creature (an Equipment can only equip a creature, CR
 *              301.5). E.g. the equipped creature is turned into a land, or an animated
 *              artifact's "until end of turn" animation wears off while still equipped.
 *            - The Equipment itself becomes a creature, so it can't legally equip another
 *              creature unless it has reconfigure (CR 301.5c). E.g. Atomic Microsizer turned
 *              into a 0/0 Robot artifact creature by Tezzeret, Cruel Captain's emblem.
 *            - The host stops matching the Equipment's own "can be attached only to …"
 *              restriction (Konda's Banner on a creature that stops being legendary).
 *          A Fortification is the same story with lands (CR 301.6): it unattaches once its host
 *          stops being a land.
 * 704.5p - A battle or creature attached to an object or player becomes unattached but
 *          remains on the battlefield.
 *
 * Enchant restrictions (CR 303.4c): an Aura's "Enchant …" ability restricts what it can *stay*
 * attached to, not just what its spell could target — the restriction is checked continuously, so
 * an Aura whose host stops matching it becomes an illegal attachment and is put into its owner's
 * graveyard by 704.5m. The Cartouche of Solidarity ruling puts it plainly: "If another player gains
 * control of either the Cartouche or the enchanted creature (but not both), then the Cartouche will
 * be enchanting an illegal permanent and be put into its owner's graveyard as a state-based action."
 * The "but not both" is why this compares the Aura's controller against the host's rather than
 * watching for a control *change* — if one player ends up with both, the attachment is legal again.
 * A host that stops being a creature at all (Pacifism on a permanent Imprisoned in the Moon turned
 * into a land) is the same story via the type predicate. The restriction is re-read from the card's
 * `auraTarget` and evaluated against the *projected* host so layer-4 type/control changes are seen.
 *
 * Protection (CR 702.16c/d): a permanent with protection from a quality can't be enchanted by
 * Auras (put into their owners' graveyards as a state-based action) or equipped by Equipment
 * (becomes unattached, stays on the battlefield) that have the stated quality. This covers
 * protection gained *after* the attachment landed — targeting-time protection is enforced by
 * `TargetValidator`. A protection whose granting effects all spare the attachment doesn't remove
 * it ("This effect doesn't remove this Aura", the Ward cycle; Spectra Ward's "doesn't remove Auras").
 */
class UnattachedAurasCheck(
    private val zones: ZoneTransitionService,
    private val cardRegistry: CardRegistry
) : StateBasedActionCheck {
    private val predicateEvaluator = zones.predicateEvaluator
    override val name = "704.5m/n/p Unattached Auras"
    override val order = SbaOrder.UNATTACHED_AURAS

    override fun check(state: GameState): ExecutionResult = check(state, state)

    override fun check(state: GameState, passStartState: GameState): ExecutionResult {
        var newState = state
        val events = mutableListOf<com.wingedsheep.engine.core.GameEvent>()
        val projected = state.projectedState

        for (entityId in state.getBattlefield()) {
            val container = state.getEntity(entityId) ?: continue
            val cardComponent = container.get<CardComponent>() ?: continue

            val remainsAttachment =
                (projected.hasType(entityId, "ENCHANTMENT") && projected.hasSubtype(entityId, "Aura")) ||
                (projected.hasType(entityId, "ARTIFACT") &&
                    (projected.hasSubtype(entityId, "Equipment") || projected.hasSubtype(entityId, "Fortification")))

            // Bestow ends instead of sending an unattached/illegal Aura to the graveyard.
            // Neither attached nor something that has to be: most of the battlefield.
            if (!remainsAttachment && !container.has<AttachedToComponent>() &&
                !container.has<com.wingedsheep.engine.mechanics.BestowedComponent>()) continue

            if (container.has<com.wingedsheep.engine.mechanics.BestowedComponent>()) {
                val host = container.get<AttachedToComponent>()?.targetId
                val hostLeft = container.get<AttachmentHostLeftComponent>()
                val illegal = !remainsAttachment || host == null || host == entityId || host !in state.getBattlefield() ||
                    !projected.hasKeyword(entityId, com.wingedsheep.engine.mechanics.BestowCasts.ENCHANT_CREATURE) ||
                    hostLeft?.lastKnownHostId == host || !projected.isCreature(host) ||
                    !com.wingedsheep.engine.handlers.predicates.EnchantRestriction.hostAllowsAura(state, projected, predicateEvaluator, entityId, host) ||
                    projected.isCreature(entityId) || projected.isBattle(entityId) ||
                    hostProtectedFromAttachment(state, projected, entityId, cardComponent, host)
                if (illegal) {
                    val (detached, detachEvents) = unattachEmittingEvent(newState, entityId)
                    newState = com.wingedsheep.engine.mechanics.BestowCasts.end(detached, entityId)
                        .updateEntity(entityId) { it.without<AttachmentHostLeftComponent>() }
                    events.addAll(detachEvents)
                }
                continue
            }

            // CR 704.5p: creatures, battles, and permanents without an attachment type come off.
            // This also clears the leave-trigger link retained when a host leaving ended bestow.
            if (projected.isBattle(entityId) || !remainsAttachment ||
                (projected.isCreature(entityId) && !projected.hasKeyword(entityId, Keyword.RECONFIGURE))) {
                if (container.has<AttachedToComponent>()) {
                    val (detached, unattachEvents) = unattachEmittingEvent(newState, entityId)
                    newState = detached.updateEntity(entityId) { it.without<AttachmentHostLeftComponent>() }
                    events.addAll(unattachEvents)
                }
                continue
            }

            // An Aura by its projected type line, not its printed one: a card returned "as an Aura
            // enchantment" (Harold and Bob, First Numens) is held to its enchant ability too.
            val isAura = projected.hasType(entityId, "ENCHANTMENT") && projected.hasSubtype(entityId, "Aura")
            val isEquipment = cardComponent.typeLine.isEquipment
            val isFortification = cardComponent.typeLine.isFortification

            if (!isAura && !isEquipment && !isFortification) continue

            // A host that died during this SBA pass was still a legal host when the pass
            // began. Its orphaned Aura is a later SBA, above the host in graveyard order.
            val priorHost = passStartState.getEntity(entityId)?.get<AttachedToComponent>()?.targetId
            if (isAura && priorHost != null && priorHost in passStartState.getBattlefield() &&
                priorHost !in state.getBattlefield()) {
                val before = passStartState.projectedState
                if (!before.isCreature(entityId) &&
                    !hostFailsEnchantRestriction(passStartState, before, entityId, cardComponent, priorHost) &&
                    !hostProtectedFromAttachment(passStartState, before, entityId, cardComponent, priorHost)) continue
            }

            // CR 400.7 / 704.5m-n: the host this attachment was on left the battlefield. The host's
            // EntityId may have returned via a blink (a same-id but *new* object), so the id-based
            // checks below can't see the leave — the leave-time marker does. An Aura goes to the
            // graveyard; an Equipment unattaches and stays on the battlefield.
            val hostLeft = container.get<AttachmentHostLeftComponent>()
            if (hostLeft != null) {
                val unmark = { st: GameState -> st.updateEntity(entityId) { c -> c.without<AttachmentHostLeftComponent>() } }
                // Only act on the marker while the attachment is *still* pointing at the host that
                // left (or is already unattached) — the marker exists for the blink case where the
                // host returns under the same EntityId. If an effect has re-attached it to a
                // different permanent in the meantime, both 704.5m and 704.5n are silent: the
                // attachment is neither unattached nor (necessarily) illegally attached, so the
                // ordinary legality checks below judge the *new* host instead. Two printed cards
                // do exactly this inside one resolution — Zack Fair attaches "an Equipment that was
                // attached to it" to another creature as it is sacrificed, and Breath of Fury
                // sacrifices its own enchanted creature and attaches itself to another creature
                // you control. Applying the marker blindly would put a legally-attached Aura into
                // its owner's graveyard.
                val current = container.get<AttachedToComponent>()
                if (current == null || current.targetId == hostLeft.lastKnownHostId) {
                    if (isAura) {
                        // CR 704.5m: an Aura whose host left is put into its owner's graveyard.
                        val result = SbaZoneMovementHelper.putPermanentInGraveyard(
                            zones,
                            newState, entityId, cardComponent, passStartState,
                            lastKnownAttachedTo = hostLeft.lastKnownHostId
                        )
                        // Consumed only now: the Aura's own departure freezes the host it recorded.
                        newState = unmark(result.newState)
                        events.addAll(result.events)
                    } else {
                        // CR 704.5n: an Equipment whose host left becomes unattached but stays on
                        // the battlefield.
                        val (detached, unattachEvents) = unattachEmittingEvent(newState, entityId)
                        // Consumed only now: the event names the host the marker recorded.
                        newState = unmark(detached)
                        events.addAll(unattachEvents)
                    }
                    continue
                }
                newState = unmark(newState)
            }

            val attachedTo = container.get<AttachedToComponent>()
            if (attachedTo == null) {
                // Transformed into an attach-to-a-player Aura face whose player isn't chosen yet
                // (CR 712.20) — TransformAttachCheck attaches it; it isn't an unattached Aura.
                if (container.has<com.wingedsheep.engine.state.components.battlefield.PendingTransformAttachComponent>()) continue
                if (isAura) {
                    // Aura not attached to anything - goes to graveyard
                    val result = SbaZoneMovementHelper.putPermanentInGraveyard(
                        zones,
                        newState, entityId, cardComponent, passStartState
                    )
                    newState = result.newState
                    events.addAll(result.events)
                }
                // Equipment not attached to anything is fine - stays on battlefield
            } else if (isAura && attachedTo.targetId in state.turnOrder) {
                // Illegal once the player has left the game, stops being what the enchant ability
                // names ("Enchant opponent" whose controller became that player, or their teammate),
                // or has protection from the Aura (CR 303.4c, 702.16c). One who has lost but not left
                // yet, or who left during this pass, was still a legal host as it began: the Aura goes
                // in a later one, after its "loses the game" trigger has seen it.
                val playerId = attachedTo.targetId
                if (playerId !in state.activePlayers &&
                    passStartState.getEntity(playerId)?.has<PlayerLeftGameComponent>() != true) continue
                val controllerId = projected.getController(entityId) ?: continue
                if (!com.wingedsheep.engine.handlers.predicates.EnchantRestriction.couldEnchantPlayer(
                        state, predicateEvaluator, cardRegistry, entityId, cardComponent, playerId, controllerId)) {
                    val result = SbaZoneMovementHelper.putPermanentInGraveyard(
                        zones, newState, entityId, cardComponent, passStartState, lastKnownAttachedTo = attachedTo.targetId)
                    newState = result.newState
                    events.addAll(result.events)
                }
                continue
            } else {
                // Check if attached target still exists on battlefield — unless this Aura's enchant
                // ability names a card in the zone its host is in ("Enchant creature card in a
                // graveyard", Animate Dead between entering and its return trigger resolving).
                if (attachedTo.targetId !in state.getBattlefield()) {
                    if (isAura && enchantsCardOffBattlefield(state, projected, entityId, cardComponent, attachedTo.targetId)) {
                        continue
                    }
                    if (isAura) {
                        // Aura's target gone - goes to graveyard
                        val result = SbaZoneMovementHelper.putPermanentInGraveyard(
                            zones,
                            newState, entityId, cardComponent, passStartState,
                            lastKnownAttachedTo = attachedTo.targetId
                        )
                        newState = result.newState
                        events.addAll(result.events)
                    } else {
                        // Equipment's target gone - just detach, stays on battlefield
                        val (detached, unattachEvents) = unattachEmittingEvent(newState, entityId)
                        newState = detached
                        events.addAll(unattachEvents)
                    }
                } else if (
                    isEquipment && (
                        // CR 704.5n: the host is no longer a legal permanent for an Equipment.
                        // An Equipment can only be attached to a creature, so once the host
                        // stops being a creature (turned into a land, animation wore off, etc.)
                        // the attachment is illegal and the Equipment unattaches.
                        !projected.isCreature(attachedTo.targetId) ||
                        // CR 301.5c / 704.5n: the Equipment itself became a creature, so it
                        // can't equip a creature unless it has reconfigure.
                        (projected.isCreature(entityId) &&
                            !projected.hasKeyword(entityId, Keyword.RECONFIGURE)) ||
                        // The host no longer matches the Equipment's own attach restriction.
                        !AttachmentMover.equipRestrictionAllows(
                            state, predicateEvaluator, cardRegistry, entityId, attachedTo.targetId
                        )
                    )
                ) {
                    // Illegal attachment: the Equipment unattaches but stays on the battlefield.
                    val (detached, unattachEvents) = unattachEmittingEvent(newState, entityId)
                    newState = detached
                    events.addAll(unattachEvents)
                } else if (isFortification && !projected.hasType(attachedTo.targetId, "LAND")) {
                    // CR 301.6 / 704.5n: a Fortification can only be attached to a land, so once the
                    // host stops being one it unattaches and stays on the battlefield. (A
                    // Fortification that became a creature already came off above, per 704.5p.)
                    val (detached, unattachEvents) = unattachEmittingEvent(newState, entityId)
                    newState = detached
                    events.addAll(unattachEvents)
                } else if (
                    isAura && hostFailsEnchantRestriction(state, projected, entityId, cardComponent, attachedTo.targetId)
                ) {
                    // CR 303.4c / 704.5m: the host no longer matches this Aura's "Enchant …"
                    // restriction (control changed hands, the host stopped being a creature, …),
                    // so the Aura is illegally attached and goes to its owner's graveyard.
                    val result = SbaZoneMovementHelper.putPermanentInGraveyard(
                        zones,
                        newState, entityId, cardComponent, passStartState,
                        lastKnownAttachedTo = attachedTo.targetId
                    )
                    newState = result.newState
                    events.addAll(result.events)
                } else if (
                    hostProtectedFromAttachment(newState, projected, entityId, cardComponent, attachedTo.targetId)
                ) {
                    // CR 702.16c/d: the host has protection from one of this attachment's colors
                    // (gained after the attachment landed — e.g. White Ward's pro-white sends an
                    // already-attached Holy Strength to the graveyard). Aura -> owner's graveyard
                    // (704.5m); Equipment -> unattaches, stays on the battlefield (704.5n).
                    if (isAura) {
                        val result = SbaZoneMovementHelper.putPermanentInGraveyard(
                            zones,
                            newState, entityId, cardComponent, passStartState,
                            lastKnownAttachedTo = attachedTo.targetId
                        )
                        newState = result.newState
                        events.addAll(result.events)
                    } else {
                        val (detached, unattachEvents) = unattachEmittingEvent(newState, entityId)
                        newState = detached
                        events.addAll(unattachEvents)
                    }
                }
            }
        }

        return ExecutionResult.success(newState, events)
    }

    /**
     * True when [hostId] fails the Aura's enchant restriction or a source-bound prohibition.
     *
     * Only the requirement's *filter* is re-evaluated — not full targeting legality. An attached
     * Aura isn't re-targeted, so hexproof/shroud/"can't be the target of" gained after the fact
     * don't dislodge it. Host-side enchantment prohibitions do apply;
     * [hostProtectedFromAttachment] handles protection separately.
     *
     * An Aura attached to a *player* is judged by `EnchantRestriction.couldEnchantPlayer` instead.
     *
     * Deliberately fails *open* — an Aura we can't judge (printing not in the registry, a
     * requirement with no filter to read) is left attached rather than destroyed, because a wrong verdict here silently removes a card from
     * the game.
     */
    private fun hostFailsEnchantRestriction(
        state: GameState,
        projected: ProjectedState,
        auraId: EntityId,
        auraCard: CardComponent,
        hostId: EntityId
    ): Boolean {
        if (!com.wingedsheep.engine.handlers.predicates.EnchantRestriction.sourceRestrictionsAllowAura(
                state, projected, predicateEvaluator, auraId, hostId)) return true
        // "you" in "Enchant creature you control" is the Aura's controller, read from the
        // projection so a control-changing effect on the Aura itself is honored.
        val controllerId = projected.getController(auraId) ?: return false
        // An enchant ability the Aura gained in place of its printed one (Animate Dead's "enchant
        // creature put onto the battlefield with this Aura") is its whole restriction now.
        com.wingedsheep.engine.handlers.predicates.EnchantRestriction.gainedRestrictionAdmits(
            state, projected, predicateEvaluator, auraId, hostId, controllerId
        )?.let { return !it }
        val requirement = com.wingedsheep.engine.handlers.predicates.EnchantRestriction
            .requirementOf(state, auraId, auraCard, cardRegistry) ?: return false
        // CR 702.5d: an Aura that enchants a player can't be attached to a permanent (one that became
        // a copy of a Curse while enchanting a creature).
        if (requirement is TargetPlayer || requirement is TargetOpponent) return true
        // An enchant ability that names only cards in another zone ("Enchant creature card in a
        // graveyard") can't be enchanting a permanent — Animate Dead whose card another effect
        // returned to the battlefield first is illegally attached.
        val clauses = com.wingedsheep.engine.handlers.predicates.EnchantRestriction.filterOf(requirement)?.clauses()
        if (clauses != null && clauses.none { it.zone == com.wingedsheep.sdk.core.Zone.BATTLEFIELD }) return true
        val satisfied = com.wingedsheep.engine.handlers.predicates.EnchantRestriction.hostSatisfies(
            state, projected, predicateEvaluator, requirement, hostId, controllerId, auraId
        ) ?: return false
        return !satisfied
    }

    /**
     * True when the Aura [auraId] is legally enchanting a card that is not on the battlefield: its
     * printed enchant ability names a card in the zone [hostId] is in and the card matches it
     * (CR 303.4a/c — "Enchant creature card in a graveyard"). An enchant ability the Aura gained in
     * place of its printed one only ever admits permanents, so it never qualifies. Protection and
     * other host-side abilities don't function off the battlefield, so only the filter is read.
     */
    private fun enchantsCardOffBattlefield(
        state: GameState,
        projected: ProjectedState,
        auraId: EntityId,
        auraCard: CardComponent,
        hostId: EntityId
    ): Boolean {
        if (state.getEntity(auraId)?.has<com.wingedsheep.engine.state.components.battlefield.GainedEnchantRestrictionComponent>() == true) {
            return false
        }
        val zone = com.wingedsheep.engine.handlers.predicates.EnchantRestriction.zoneOf(state, hostId) ?: return false
        if (zone == com.wingedsheep.sdk.core.Zone.BATTLEFIELD) return false
        val requirement = com.wingedsheep.engine.handlers.predicates.EnchantRestriction
            .requirementOf(state, auraId, auraCard, cardRegistry) ?: return false
        val controllerId = projected.getController(auraId) ?: return false
        return com.wingedsheep.engine.handlers.predicates.EnchantRestriction.hostSatisfies(
            state, projected, predicateEvaluator, requirement, hostId, controllerId, auraId, hostZone = zone
        ) == true
    }

    /**
     * CR 702.16c/d, asked of an attachment already on its host, so a protection whose granting
     * effects all spare it doesn't remove it — see
     * [com.wingedsheep.engine.handlers.predicates.EnchantRestriction.hostProtectedFromAttachment].
     */
    private fun hostProtectedFromAttachment(
        state: GameState,
        projected: ProjectedState,
        attachmentId: EntityId,
        attachmentCard: CardComponent,
        hostId: EntityId
    ): Boolean = com.wingedsheep.engine.handlers.predicates.EnchantRestriction.hostProtectedFromAttachment(
        state, projected, attachmentId, attachmentCard, hostId, alreadyAttached = true
    )
}
