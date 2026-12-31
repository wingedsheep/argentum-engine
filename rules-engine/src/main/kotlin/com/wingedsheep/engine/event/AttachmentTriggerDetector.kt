package com.wingedsheep.engine.event

import com.wingedsheep.engine.core.AbilityActivatedEvent
import com.wingedsheep.engine.core.AttackersDeclaredEvent
import com.wingedsheep.engine.core.BecomesTargetEvent
import com.wingedsheep.engine.core.BlockingRelationshipsEvent
import com.wingedsheep.engine.core.DamageDealtEvent
import com.wingedsheep.engine.core.PermanentTappedForManaEvent
import com.wingedsheep.engine.core.TappedEvent
import com.wingedsheep.engine.core.TransformedEvent
import com.wingedsheep.engine.core.TurnFaceUpEvent
import com.wingedsheep.engine.core.UntappedEvent
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.TriggerBinding
import com.wingedsheep.engine.core.GameEvent as EngineGameEvent

/**
 * Handles all aura/equipment "enchanted/equipped creature" triggers using the unified
 * [TriggerBinding.ATTACHED] binding. Instead of matching specific attachment event types,
 * this detector checks if general events (DamageDealtEvent, AttackersDeclaredEvent, etc.)
 * match ATTACHED-bound triggers on auras/equipment attached to the event's entity.
 */
class AttachmentTriggerDetector(
    private val abilityResolver: TriggerAbilityResolver,
    private val matcher: TriggerMatcher,
) {

    /**
     * Unified detection for all ATTACHED-bound triggers on battlefield auras/equipment.
     * Extracts relevant entity IDs from the engine event, looks them up in the aurasByTarget
     * index, and checks each ATTACHED trigger against the event.
     */
    fun detectAttachmentTriggers(
        state: GameState,
        event: EngineGameEvent,
        triggers: MutableList<PendingTrigger>,
        index: TriggerIndex,
        /** Permanents this batch took off the battlefield, by entity — see [lastKnownAttachments]. */
        battlefieldDepartures: Map<com.wingedsheep.sdk.model.EntityId, ZoneChangeEvent>,
        /** The attachments' abilities as the event is judged — see [ConditionalSelfGrants.frozenBy]. */
        asOfEvent: (List<TriggerIndex.IndexedEntity>) -> List<TriggerIndex.IndexedEntity>,
    ) {
        val relevantIds = getRelevantEntityIds(event)
        if (relevantIds.isEmpty()) return

        val isZoneChange = event is ZoneChangeEvent

        for (entityId in relevantIds) {
            val live = asOfEvent(index.aurasByTarget[entityId].orEmpty())
            // When the attached permanent left the battlefield, the live links may already be torn
            // down — see [lastKnownAttachments].
            val entries = live + lastKnownAttachments(state, event, entityId, index, live, battlefieldDepartures)
            for (entry in entries) {
                for (ability in entry.abilities) {
                    if (ability.binding != TriggerBinding.ATTACHED) continue
                    // For zone-change events on the attached creature (e.g., creature dies),
                    // skip auras — they go to graveyard with the creature and are handled by
                    // DeathAndLeaveTriggerDetector.detectDeadAuraAttachmentTriggers via the
                    // aura's own ZoneChangeEvent. Only equipment stays on the battlefield.
                    // A zone-change event can only match a zone-change atom, so an AnyOf holding
                    // one is skipped the same way.
                    if (isZoneChange && ability.trigger.hasZoneChangeAtom() &&
                        !entry.cardComponent.typeLine.isEquipment) continue
                    if (matchesAttachedTrigger(ability.trigger, event, entityId, entry.controllerId, entry.entityId, state)) {
                        triggers.add(
                            PendingTrigger(
                                ability = ability,
                                sourceId = entry.entityId,
                                sourceName = entry.cardComponent.name,
                                controllerId = entry.controllerId,
                                dealsDamageAtom = if (event !is DamageDealtEvent) null else dealsDamageAtoms(ability).firstOrNull {
                                    matchesAttachedTrigger(it.pattern, event, entityId, entry.controllerId, entry.entityId, state)
                                },
                                triggerContext = buildTriggerContext(state, event, entityId)
                            )
                        )
                    }
                }
            }
        }
    }

    /**
     * The Equipment that was attached to a permanent leaving the battlefield but is no longer
     * linked to it in [TriggerIndex.aurasByTarget] — CR 608.2h last-known information.
     *
     * Needed because the timing of the unattach depends on *how* the host left. A destroy or
     * bounce effect emits the [ZoneChangeEvent] during resolution, and triggers are detected
     * while the link is still live. A death by state-based action does not: `LETHAL_DAMAGE`
     * (CR 704.5g) and `UNATTACHED_AURAS` (CR 704.5m) run in the *same* SBA pass, so by the time
     * the batch's events reach trigger detection the Equipment is already unattached and the
     * index no longer connects it to its dead host. Without this fallback, "whenever equipped
     * creature dies" would fire on removal but silently no-op on combat damage — the far more
     * common way a creature actually dies.
     *
     * Only Equipment is reconstructed from the battlefield: an Aura goes to the graveyard along
     * with its host.
     *
     * The same SBA pass strands a damage trigger: an equipped creature that dies to the very combat
     * damage it dealt (or was dealt) is unattached before detection, yet the ability triggered when
     * the damage happened (CR 603.2). So a [DamageDealtEvent] carries the attachments its source
     * and its recipient had at that instant — [DamageDealtEvent.sourceAttachmentIds] for [hostId]
     * as the source, the recipient's [DamageDealtEvent.targetLastKnown] for [hostId] as the
     * recipient.
     *
     * An Aura is stranded the same way, one step further: `UNATTACHED_AURAS` puts it into the
     * graveyard in that pass, so "whenever enchanted creature deals damage" (Visions of Brutality,
     * Spirit Link) would miss the very damage that killed its host. For a damage event only, an
     * attachment that has since left the battlefield in this batch is rebuilt from its own
     * departure snapshot in [battlefieldDepartures] — the abilities and controller it had on the
     * battlefield as the damage was dealt (CR 603.2, 603.10; its controller controls the trigger,
     * CR 603.3a). A zone-change event never takes this route: an Aura that left with its host is
     * handled from its own [ZoneChangeEvent] by
     * [DeathAndLeaveTriggerDetector.detectDeadAuraAttachmentTriggers].
     *
     * [live] entries are excluded so an attachment the index still knows about is never counted
     * twice.
     */
    private fun lastKnownAttachments(
        state: GameState,
        event: EngineGameEvent,
        hostId: com.wingedsheep.sdk.model.EntityId,
        index: TriggerIndex,
        live: List<TriggerIndex.IndexedEntity>,
        battlefieldDepartures: Map<com.wingedsheep.sdk.model.EntityId, ZoneChangeEvent>,
    ): List<TriggerIndex.IndexedEntity> {
        val attachmentIds = when (event) {
            is ZoneChangeEvent -> event.lastKnown?.attachmentIds.orEmpty()
            is DamageDealtEvent -> when (hostId) {
                event.sourceId -> event.sourceAttachmentIds
                event.targetId -> event.targetLastKnown?.attachmentIds.orEmpty()
                else -> emptyList()
            }
            else -> emptyList()
        }
        if (attachmentIds.isEmpty()) return emptyList()

        val alreadyLive = live.mapTo(mutableSetOf()) { it.entityId }
        val battlefield = state.getBattlefield()
        return attachmentIds.mapNotNull { attachmentId ->
            if (attachmentId in alreadyLive) return@mapNotNull null
            if (attachmentId !in battlefield) {
                return@mapNotNull if (event is DamageDealtEvent) {
                    departedAttachment(state, attachmentId, index, battlefieldDepartures[attachmentId])
                } else null
            }
            val container = state.getEntity(attachmentId) ?: return@mapNotNull null
            val cardComponent = container
                .get<com.wingedsheep.engine.state.components.identity.CardComponent>()
                ?: return@mapNotNull null
            if (!cardComponent.typeLine.isEquipment) return@mapNotNull null
            val controllerId = state.controllerOf(attachmentId) ?: return@mapNotNull null
            val abilities = abilityResolver.getTriggeredAbilities(
                attachmentId, cardComponent.cardDefinitionId, state, index.statics
            )
            if (abilities.isEmpty()) return@mapNotNull null
            TriggerIndex.IndexedEntity(
                entityId = attachmentId,
                cardComponent = cardComponent,
                controllerId = controllerId,
                abilities = abilities,
            )
        }
    }

    /**
     * An attachment that was on the battlefield when its host dealt or was dealt damage but left in
     * the same batch, triggering as the permanent it last was there: its controller then controls
     * the ability (CR 603.3a), and a face-down or ability-stripped attachment had none to trigger
     * ([TriggerAbilityResolver.getDepartedTriggeredAbilities] reads both off the snapshot).
     */
    private fun departedAttachment(
        state: GameState,
        attachmentId: com.wingedsheep.sdk.model.EntityId,
        index: TriggerIndex,
        departure: ZoneChangeEvent?,
    ): TriggerIndex.IndexedEntity? {
        val lastKnown = departure?.lastKnown ?: return null
        val cardComponent = state.getEntity(attachmentId)
            ?.get<com.wingedsheep.engine.state.components.identity.CardComponent>() ?: return null
        val definitionId = lastKnown.cardDefinitionId ?: cardComponent.cardDefinitionId
        val abilities = abilityResolver.getDepartedTriggeredAbilities(departure, definitionId, state, index.statics)
        if (abilities.isEmpty()) return null
        return TriggerIndex.IndexedEntity(
            entityId = attachmentId,
            cardComponent = cardComponent,
            controllerId = lastKnown.controllerId ?: departure.ownerId,
            abilities = abilities,
        )
    }

    /**
     * Extract entity IDs from the engine event that should be looked up in aurasByTarget.
     * Returns a list because damage events need to check both source and target.
     */
    private fun getRelevantEntityIds(event: EngineGameEvent): List<com.wingedsheep.sdk.model.EntityId> {
        return when (event) {
            is DamageDealtEvent -> {
                // Check both target (for "enchanted creature/player takes damage") and
                // source (for "enchanted creature deals damage"). The target id is included
                // even when it's a player so "whenever enchanted player is dealt damage"
                // auras (Grievous Wound) fire — aurasByTarget only resolves to player-attached
                // auras for that id, so non-enchant-player damage stays a no-op lookup.
                buildList {
                    add(event.targetId)
                    // An attached ability is tested against both roles on a single visit.
                    event.sourceId?.takeIf { it != event.targetId }?.let { add(it) }
                }
            }
            is AttackersDeclaredEvent -> event.attackers
            // "Whenever enchanted creature blocks" — the creatures that just became blockers.
            is BlockingRelationshipsEvent -> event.newBlockers.toList()
            is TurnFaceUpEvent -> listOf(event.entityId)
            is TappedEvent -> listOf(event.entityId)
            // "Whenever enchanted / fortified land is tapped for mana" (C.A.M.P.).
            is PermanentTappedForManaEvent -> listOf(event.permanentId)
            is UntappedEvent -> listOf(event.entityId)
            // "When equipped creature transforms" (Neglected Heirloom). A transform flips the
            // permanent in place, so the Equipment is still attached when the event fires.
            is TransformedEvent -> listOf(event.entityId)
            // "an ability of enchanted artifact … was activated" (Artifact Possession) — the
            // activated ability's source is the enchanted permanent.
            is AbilityActivatedEvent -> listOf(event.sourceId)
            // "enchanted creature becomes the target of an Aura spell" (Brinebound Gift). The
            // targeted object is the aura's host; the targeting source is checked by the matcher.
            is BecomesTargetEvent -> listOf(event.targetEntityId)
            is ZoneChangeEvent -> {
                if (event.isBattlefieldDeparture) listOf(event.entityId) else emptyList()
            }
            else -> emptyList()
        }
    }

    /**
     * Check whether an ATTACHED trigger's event type matches the given engine event
     * for a specific attached entity.
     */
    private fun matchesAttachedTrigger(
        trigger: EventPattern,
        event: EngineGameEvent,
        attachedEntityId: com.wingedsheep.sdk.model.EntityId,
        auraControllerId: com.wingedsheep.sdk.model.EntityId,
        auraId: com.wingedsheep.sdk.model.EntityId,
        state: GameState
    ): Boolean {
        return when (trigger) {
            is EventPattern.DamageReceivedEvent -> {
                event is DamageDealtEvent && event.targetId == attachedEntityId &&
                    matcher.matchesDamageType(trigger.damageType, event)
            }
            is EventPattern.DealsDamageEvent -> {
                event is DamageDealtEvent &&
                    event.sourceId == attachedEntityId &&
                    matcher.matchesDealsDamageTrigger(trigger, event, state, auraControllerId, auraId)
            }
            is EventPattern.AttackEvent -> {
                event is AttackersDeclaredEvent && attachedEntityId in event.attackers &&
                    // Apply the trigger's attack-time predicates (e.g. AttackPredicate.Alone for
                    // Bilbo's Ring) — the same conjunctive check the main loop runs at declaration,
                    // which the ATTACHED path must not skip.
                    trigger.requires.all { matcher.matchesAttackPredicate(it, event, attachedEntityId, state) }
            }
            // "Whenever enchanted creature blocks" (Imprison). The DSL rejects a blocked-attacker
            // count off the SELF binding, and "blocks a [filter]" fans out per attacker in the main
            // loop (TriggerIndex keeps it out of this path), so the host being among this
            // declaration's new blockers is the whole match.
            is EventPattern.BlockEvent -> {
                trigger.attackerFilter == null &&
                    event is BlockingRelationshipsEvent && attachedEntityId in event.newBlockers
            }
            // "Whenever enchanted creature attacks or blocks" — Triggers.or over attached atoms.
            is EventPattern.AnyOf -> trigger.events.any {
                matchesAttachedTrigger(it, event, attachedEntityId, auraControllerId, auraId, state)
            }
            is EventPattern.TapEvent -> {
                if (event !is TappedEvent || event.entityId != attachedEntityId) return false
                // A named or excluded tap cause narrows the ATTACHED path too.
                if (!trigger.matchesCause(event.reason)) return false
                // "Whenever you tap …" attribution applies on the ATTACHED path too; relative to
                // the aura/equipment's controller, as everywhere else here.
                val tapper = trigger.tapper ?: return true
                val tappedById = event.tappedById ?: return false
                matcher.matchesPlayer(state, tapper, tappedById, auraControllerId)
            }
            // "Whenever fortified land is tapped for mana" (C.A.M.P.) — identity with the host, then
            // the tapper axis relative to the attachment's controller (Each for the passive voice)
            // and the pattern's optional land filter, as on the main path.
            is EventPattern.PermanentTappedForMana -> {
                if (event !is PermanentTappedForManaEvent || event.permanentId != attachedEntityId) return false
                if (!matcher.matchesPlayer(state, trigger.player, event.tapperId, auraControllerId)) return false
                val filter = trigger.permanentFilter ?: return true
                matcher.matchesPermanentFilter(state, filter, event.permanentId, auraId, auraControllerId)
            }
            // "Whenever equipped creature becomes untapped" (Fishing Pole). UntapEvent carries no
            // filter, so identity with the attached permanent is the whole match.
            is EventPattern.UntapEvent -> {
                event is UntappedEvent && event.entityId == attachedEntityId
            }
            is EventPattern.AbilityActivatedEvent -> {
                if (event !is AbilityActivatedEvent) return false
                if (event.sourceId != attachedEntityId) return false
                if (!matcher.matchesPlayer(state, trigger.player, event.controllerId, auraControllerId)) return false
                // The same activation-kind axes as the main matcher ({T}-in-cost, mana gate, …).
                matcher.matchesActivationKind(state, trigger, event)
            }
            is EventPattern.TurnFaceUpEvent -> {
                event is TurnFaceUpEvent && event.entityId == attachedEntityId
            }
            // "Whenever enchanted creature becomes the target of an Aura spell" (Brinebound Gift).
            // Identity with the host settles the binding, then the full SELF matcher runs every
            // other axis (spellsOnly, sourceFilter, byYou, targetFilter) against the aura's own
            // controller — reusing it rather than restating it keeps the two paths from drifting.
            is EventPattern.BecomesTargetEvent -> {
                !trigger.batch && event is BecomesTargetEvent && event.targetEntityId == attachedEntityId &&
                    matcher.matchesBecomesTargetTrigger(
                        trigger, TriggerBinding.ANY, event, auraId, auraControllerId, state
                    )
            }
            // "When equipped creature transforms" (Neglected Heirloom). Identity with the attached
            // permanent plus the pattern's direction filter is the whole match — the same two checks
            // TriggerMatcher applies on the SELF path.
            is EventPattern.TransformEvent -> {
                if (event !is TransformedEvent || event.entityId != attachedEntityId) return false
                trigger.intoBackFace == null || trigger.intoBackFace == event.intoBackFace
            }
            is EventPattern.ZoneChangeEvent -> {
                if (event !is ZoneChangeEvent) return false
                if (event.entityId != attachedEntityId) return false
                if (trigger.from != null && event.fromZone != trigger.from) return false
                if (trigger.to != null && event.toZone != trigger.to) return false
                true
            }
            else -> false
        }
    }

    /**
     * Build trigger context from the engine event, using the attached entity as the triggering entity.
     */
    private fun buildTriggerContext(
        state: GameState,
        event: EngineGameEvent,
        attachedEntityId: com.wingedsheep.sdk.model.EntityId
    ): TriggerContext {
        return when (event) {
            is DamageDealtEvent -> TriggerContext.fromEvent(event).let { context ->
                if (event.targetId in state.turnOrder) context.copy(triggeringPlayerId = event.targetId) else context
            }
            // The attached creature's last-known information (types, P/T, counters) — "whenever
            // equipped creature dies" effects compare against it as it last existed (CR 608.2h).
            is ZoneChangeEvent -> TriggerContext.fromEvent(event)
            // The tapper and the colors of the mana the land produced (C.A.M.P.).
            is PermanentTappedForManaEvent -> TriggerContext.fromEvent(event)
            // The activated ability on the stack, so "counter that ability" reaches it (Imprison);
            // a mana ability never uses the stack, so it falls back to the permanent.
            is AbilityActivatedEvent -> TriggerContext.fromEvent(event)
            else -> TriggerContext(triggeringEntityId = attachedEntityId)
        }
    }
}

private fun EventPattern.hasZoneChangeAtom(): Boolean = when (this) {
    is EventPattern.ZoneChangeEvent -> true
    is EventPattern.AnyOf -> events.any { it.hasZoneChangeAtom() }
    else -> false
}
