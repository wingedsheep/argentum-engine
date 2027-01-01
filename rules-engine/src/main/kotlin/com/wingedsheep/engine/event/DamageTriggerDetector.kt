package com.wingedsheep.engine.event

import com.wingedsheep.engine.state.components.battlefield.entitiesChoice
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.events.DamagePredicate

import com.wingedsheep.engine.mechanics.monarch.MonarchService
import com.wingedsheep.engine.core.DamageDealtEvent
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.core.GameEvent as EngineGameEvent
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.LastKnownPermanentComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.stack.EntitySnapshot
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TriggerBinding
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.events.Recipient

/**
 * Handles all damage-related triggers.
 */
class DamageTriggerDetector(
    private val abilityResolver: TriggerAbilityResolver,
    private val matcher: TriggerMatcher
) {


    /**
     * Detect "whenever this creature is dealt damage" triggers on creatures that
     * are no longer on the battlefield (e.g., died from the damage via SBAs).
     * Similar to detectDeathTriggers pattern.
     */
    fun detectDamageReceivedTriggers(
        state: GameState,
        statics: BattlefieldStaticsIndex,
        event: DamageDealtEvent,
        triggers: MutableList<PendingTrigger>,
        targetDeparture: ZoneChangeEvent? = null,
    ) {
        val damaged = damagedPermanent(state, statics, event, targetDeparture) ?: return

        for (ability in damaged.abilities) {
            val trigger = ability.trigger
            // Only the recipient form ("is dealt damage") here; the per-source form ("a source
            // deals damage to this") is handled, dead or alive, by detectDamagedBySourceTriggers.
            if (trigger is EventPattern.DamageReceivedEvent && trigger.source == null &&
                ability.binding == TriggerBinding.SELF && matcher.matchesDamageType(trigger.damageType, event)
            ) {
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = event.targetId,
                        sourceName = damaged.name,
                        sourceBattlefieldTimestamp = damaged.departed?.battlefieldEntryTimestamp,
                        lastKnownSourceSnapshot = damaged.departed,
                        controllerId = damaged.controllerId,
                        triggerContext = TriggerContext.fromEvent(event)
                    )
                )
            }
        }
    }

    fun detectDamageSourceTriggers(
        state: GameState,
        statics: BattlefieldStaticsIndex,
        event: DamageDealtEvent,
        triggers: MutableList<PendingTrigger>,
        projected: ProjectedState,
        /** The source's departure in this batch, when the damage it dealt also took it off the battlefield. */
        sourceDeparture: ZoneChangeEvent? = null,
    ) {
        val sourceId = event.sourceId ?: return
        val container = state.getEntity(sourceId)
        // The source left the battlefield after dealing the damage, moved by the same instruction.
        // Its trigger still fires (CR 603.10) and resolves
        // against it as it last existed there (CR 608.2h): the departure snapshot rides on the
        // pending trigger, and is the only record left of a token that has ceased to exist.
        val departed = if (sourceId in state.getBattlefield()) null
            else sourceDeparture?.lastKnown
                ?: container?.get<LastKnownPermanentComponent>()?.snapshot?.takeIf { it.entityId == sourceId }
        // A source that left in this batch triggers as the permanent it was: its controller then
        // controls the ability (CR 603.3a — a stolen creature's trigger isn't its owner's), and a
        // face-down or ability-stripped permanent had no abilities to trigger.
        val departure = sourceDeparture?.takeIf { sourceId !in state.getBattlefield() }
        val lastKnown = departure?.lastKnown
        val departedDefinitionId = lastKnown?.cardDefinitionId
            ?: container?.get<CardComponent>()?.cardDefinitionId
        if (departure != null && lastKnown != null && departedDefinitionId != null) {
            val abilities = abilityResolver.getDepartedTriggeredAbilities(departure, departedDefinitionId, state, statics)
            addDealsDamageTriggers(
                abilities, event, state, lastKnown.controllerId ?: departure.ownerId, sourceId,
                departure.entityName, departed, triggers,
            )
            return
        }
        if (container == null) return
        // A permanent that left in an earlier batch (a sacrifice paid as a cost) was gone before it
        // dealt this damage, so its abilities no longer functioned (CR 113.6).
        if (departed != null && departure == null && sourceId !in state.stack) return
        val cardComponent = container.get<CardComponent>() ?: return
        // Fall back to ownerId if ControllerComponent was stripped (e.g., creature died to SBA
        // during combat damage, but its damage trigger should still fire per Rule 603.10)
        val controllerId = projected.getController(sourceId)
            ?: container.get<SpellOnStackComponent>()?.casterId
            ?: container.get<ControllerComponent>()?.playerId
            ?: cardComponent.ownerId ?: return

        val abilities = abilityResolver.getTriggeredAbilities(sourceId, cardComponent.cardDefinitionId, state, statics)
        addDealsDamageTriggers(abilities, event, state, controllerId, sourceId, cardComponent.name, departed, triggers)
    }

    private fun addDealsDamageTriggers(
        abilities: List<TriggeredAbility>,
        event: DamageDealtEvent,
        state: GameState,
        controllerId: EntityId,
        sourceId: EntityId,
        sourceName: String,
        departed: EntitySnapshot?,
        triggers: MutableList<PendingTrigger>,
    ) {
        for (ability in abilities) {
            // Pass the ability's controller and source so the recipient's relative readings
            // ("a creature an opponent controls", "enchanted player") resolve against them.
            val atom = matchedAtom(ability, event, state, controllerId, sourceId) ?: continue
            if (atom.binding != TriggerBinding.SELF) continue
            triggers.add(
                PendingTrigger(
                    ability = ability,
                    firedAtom = atom.asTriggerAtom(),
                    sourceId = sourceId,
                    sourceName = sourceName,
                    sourceBattlefieldTimestamp = departed?.battlefieldEntryTimestamp,
                    lastKnownSourceSnapshot = departed,
                    controllerId = controllerId,
                    // fromEvent already sets triggeringEntityId = event.targetId (the damaged
                    // player for a deals-damage-to-a-player trigger), and both
                    // Player.TriggeringPlayer and ControllerPredicate.ControlledByTriggeringPlayer
                    // resolve as `triggeringPlayerId ?: triggeringEntityId`, so "…to a player,
                    // destroy target artifact that player controls" (Dreadmaw's Ire) resolves to
                    // the damaged player without any extra triggeringPlayerId copy here.
                    triggerContext = TriggerContext.fromEvent(event)
                )
            )
        }
    }

    /**
     * The "deals damage" atom of [ability] that [event] fires: the ability's own pattern, or the
     * first matching one of a `Triggers.or(...)`, so that one damage event fires a disjunction once
     * however many of its atoms it matches. Each detector acts only on the atoms it owns (its
     * binding and [damageObserverBucket]). Null when nothing matches.
     *
     * Observer batches ("one or more creatures deal damage") are left out: they count whole event
     * batches and belong to [detectDamageObserverBatchTriggers].
     */
    private fun matchedAtom(
        ability: TriggeredAbility,
        event: DamageDealtEvent,
        state: GameState,
        controllerId: EntityId,
        sourceId: EntityId,
    ): DealsDamageAtom? = dealsDamageAtoms(ability).firstOrNull { atom ->
        val bound = if (atom.binding == TriggerBinding.SELF) event.sourceId == sourceId
            else !atom.pattern.batch && observes(atom.binding, event, sourceId)
        bound && matcher.matchesDealsDamageTrigger(atom.pattern, event, state, controllerId, sourceId)
    }

    /** A damaged permanent as its own damage triggers see it; [departed] is set once it has left. */
    private class DamagedPermanent(
        val name: String,
        val controllerId: EntityId,
        val abilities: List<TriggeredAbility>,
        val departed: EntitySnapshot?,
    )

    /**
     * The permanent [event] damaged, with the triggered abilities it had and the player who
     * controls them (CR 603.3a) — its controller, not its owner. One this batch took off the
     * battlefield ([departure]: it died to the damage) is read as it last existed there
     * (CR 603.10): a token is still named, a copy still has the copied abilities, and one that had
     * lost its abilities, or was face down (CR 708.2), has only those it gained. Null when
     * nothing can trigger.
     */
    private fun damagedPermanent(
        state: GameState,
        statics: BattlefieldStaticsIndex,
        event: DamageDealtEvent,
        departure: ZoneChangeEvent?,
    ): DamagedPermanent? {
        val targetId = event.targetId
        val container = state.getEntity(targetId)
        val card = container?.get<CardComponent>()
        val onBattlefield = targetId in state.getBattlefield()
        val lastKnown = departure?.lastKnown?.takeUnless { onBattlefield }
        val departedDefinitionId = lastKnown?.cardDefinitionId ?: card?.cardDefinitionId
        if (departure != null && lastKnown != null && departedDefinitionId != null) {
            return DamagedPermanent(
                name = departure.entityName,
                controllerId = event.targetLastKnown?.controllerId ?: lastKnown.controllerId ?: departure.ownerId,
                abilities = abilityResolver.getDepartedTriggeredAbilities(departure, departedDefinitionId, state, statics),
                departed = lastKnown,
            )
        }
        if (container == null || card == null) return null
        val controllerId = (if (onBattlefield) state.projectedState.getController(targetId)
            else event.targetLastKnown?.controllerId ?: card.ownerId) ?: return null
        return DamagedPermanent(
            name = card.name,
            controllerId = controllerId,
            abilities = abilityResolver.getTriggeredAbilities(
                targetId, card.cardDefinitionId, state, statics,
                ownAbilities = !(event.targetLastKnown?.hadHiddenText ?: event.targetWasFaceDown) && abilityResolver.hasOwnAbilities(state, targetId),
            ),
            departed = null,
        )
    }

    /**
     * Detect the per-source "whenever [a source matching X] deals damage to this" triggers
     * (Tephraderm: "a creature", "a spell"; Nested Ghoul and Belltower Sphinx: "a source"). One
     * trigger per damage source, even when several deal damage at once (Nested Ghoul's ruling).
     * The triggering entity is the damage SOURCE, for retaliation effects and "that source's
     * controller".
     *
     * Neither end has to still be on the battlefield: the damaged permanent may have died to the
     * damage, and combat damage is dealt simultaneously, so the attacker may have died to the same
     * exchange (CR 603.10). The source filter is evaluated by [TriggerMatcher.matchesDamageSourceFilter]:
     * live while the source is still the object that dealt the damage, as it last existed once it
     * has left its zone.
     */
    fun detectDamagedBySourceTriggers(
        state: GameState,
        statics: BattlefieldStaticsIndex,
        event: DamageDealtEvent,
        triggers: MutableList<PendingTrigger>,
        targetDeparture: ZoneChangeEvent? = null,
    ) {
        val sourceId = event.sourceId ?: return
        val damagedEntityId = event.targetId
        val damaged = damagedPermanent(state, statics, event, targetDeparture) ?: return

        for (ability in damaged.abilities) {
            val trigger = ability.trigger
            if (trigger !is EventPattern.DamageReceivedEvent || ability.binding != TriggerBinding.SELF) continue
            val sourceFilter = trigger.source ?: continue
            if (!matcher.matchesDamageType(trigger.damageType, event)) continue
            // "A source" asks nothing of the source, so it needn't still exist (a token that
            // dealt the damage and died to the same combat exchange has ceased to exist).
            if (sourceFilter != GameObjectFilter.Any &&
                !matcher.matchesDamageSourceFilter(sourceFilter, event, state, damaged.controllerId, damagedEntityId)
            ) continue
            triggers.add(
                PendingTrigger(
                    ability = ability,
                    sourceId = damagedEntityId,
                    sourceName = damaged.name,
                    sourceBattlefieldTimestamp = damaged.departed?.battlefieldEntryTimestamp,
                    lastKnownSourceSnapshot = damaged.departed,
                    controllerId = damaged.controllerId,
                    triggerContext = TriggerContext(
                        triggeringEntityId = sourceId,
                        damageSourceId = sourceId,
                        damageRecipientId = damagedEntityId,
                        damageSourceControllerId = event.sourceLastKnown?.controllerId,
                        damageSourceSnapshot = event.sourceLastKnown,
                        damageRecipientControllerId = event.targetLastKnown?.controllerId,
                        damageAmount = event.amount
                    )
                )
            )
        }
    }

    /**
     * Detect "whenever [a source matching X] deals damage to you" triggers on permanents
     * controlled by the damaged player. Uses pre-indexed damage-to-you observers
     * instead of scanning all battlefield permanents.
     *
     * *What* may deal the damage comes from the trigger's own `sourceFilter`, not from a hardcoded
     * type check here: `GameObjectFilter.Creature` for Aurification's "whenever a creature deals
     * damage to you", `Any.opponentControls()` for Farsight Mask's "a source an opponent controls",
     * and null for Sun Droplet's source-blind "whenever you're dealt damage" — which must fire for
     * a burn spell or an artifact just as it does for a creature.
     */
    fun detectDamageToControllerTriggers(
        state: GameState,
        event: DamageDealtEvent,
        triggers: MutableList<PendingTrigger>,
        projected: ProjectedState,
        index: TriggerIndex
    ) {
        val damageSourceId = event.sourceId ?: return
        val damagedPlayerId = event.targetId

        for (entry in index.damageToYouObservers) {
            // Only triggers on permanents controlled by the damaged player
            if (entry.controllerId != damagedPlayerId) continue

            for (ability in entry.abilities) {
                val atom = matchedAtom(ability, event, state, entry.controllerId, entry.entityId) ?: continue
                if (atom.isObserverIn(DamageObserverBucket.ToYou)) {
                    triggers.add(
                        PendingTrigger(
                            ability = ability,
                            firedAtom = atom.asTriggerAtom(),
                            sourceId = entry.entityId,
                            sourceName = entry.cardComponent.name,
                            controllerId = entry.controllerId,
                            triggerContext = TriggerContext(
                                triggeringEntityId = damageSourceId,
                                damageSourceId = damageSourceId,
                                damageRecipientId = damagedPlayerId,
                                damageSourceControllerId = event.sourceLastKnown?.controllerId,
                                damageSourceSnapshot = event.sourceLastKnown,
                                damageAmount = event.amount
                            )
                        )
                    )
                }
            }
        }
    }

    /**
     * Detect general damage observer triggers (DealsDamageEvent with ANY binding)
     * that aren't handled by the specialized detectDamageToControllerTriggers or
     * detectSubtypeDamageToPlayerTriggers methods.
     * E.g., Kazarov: "Whenever a creature an opponent controls is dealt damage"
     */
    fun detectDamageObserverTriggers(
        state: GameState,
        event: DamageDealtEvent,
        triggers: MutableList<PendingTrigger>,
        index: TriggerIndex
    ) {
        for (entry in index.damageObservers) {
            for (ability in entry.abilities) {
                matchDamageObserver(
                    state = state,
                    event = event,
                    triggers = triggers,
                    ability = ability,
                    sourceId = entry.entityId,
                    sourceName = entry.cardComponent.name,
                    controllerId = entry.controllerId,
                    // The entity's other damage triggers belong to the to-you / subtype paths, which
                    // would otherwise fire them a second time.
                    bucket = DamageObserverBucket.General
                )
            }
        }

        // Global granted abilities are attached to no permanent, so they are absent from every
        // battlefield index — and the generic TriggerMatcher deliberately returns false for
        // DealsDamageEvent (all damage patterns route here). Without this pass a floating
        // "whenever a creature you control deals combat damage to a player" ability (Mistway Spy's
        // turned-face-up payoff) would never fire. They are few and only live for their duration,
        // so the extra walk costs nothing on a board without one.
        for (global in state.globalGrantedTriggeredAbilities) {
            matchDamageObserver(
                state = state,
                event = event,
                triggers = triggers,
                ability = global.ability,
                sourceId = global.sourceId,
                sourceName = global.sourceName,
                controllerId = global.controllerId
            )
        }
    }

    /**
     * The monarch's inherent combat-damage steal (CR 725.2): "Whenever a creature deals combat damage
     * to the monarch, its controller becomes the monarch."
     *
     * The rule gives it no source and has the monarch control it, so — like the inherent speed
     * ability — it is synthesized for the current monarch only, with the monarch's player entity as
     * source and controller, and matched exactly like any other damage observer. See [MonarchAbilities].
     */
    fun detectMonarchStealTrigger(
        state: GameState,
        event: DamageDealtEvent,
        triggers: MutableList<PendingTrigger>
    ) {
        val monarch = state.monarch ?: return
        matchDamageObserver(
            state = state,
            event = event,
            triggers = triggers,
            ability = MonarchAbilities.combatDamageSteal,
            sourceId = monarch,
            sourceName = MonarchService.SOURCE_NAME,
            controllerId = monarch
        )
    }

    /**
     * Match one observer's [EventPattern.DealsDamageEvent] atoms against [event] and queue it.
     * Shared by the indexed battlefield observers and the global granted abilities, which differ
     * only in where their identity comes from. [bucket] limits it to the atoms of that index; null
     * for an observer that is in no index.
     */
    private fun matchDamageObserver(
        state: GameState,
        event: DamageDealtEvent,
        triggers: MutableList<PendingTrigger>,
        ability: com.wingedsheep.sdk.scripting.TriggeredAbility,
        sourceId: EntityId,
        sourceName: String,
        controllerId: EntityId,
        bucket: DamageObserverBucket? = null
    ) {
        val atom = matchedAtom(ability, event, state, controllerId, sourceId) ?: return
        if (atom.binding == TriggerBinding.SELF || bucket != null && !atom.isObserverIn(bucket)) return
        val trigger = atom.pattern
        // When the trigger has a sourceFilter (e.g., "creature you control deals
        // combat damage"), the triggering entity is the damage SOURCE (the creature),
        // not the damage recipient. This allows effects like "exile it" to reference
        // the creature that dealt damage.
        triggers.add(
            PendingTrigger(
                ability = ability,
                firedAtom = atom.asTriggerAtom(),
                sourceId = sourceId,
                sourceName = sourceName,
                controllerId = controllerId,
                triggerContext = observerContext(trigger, event, state).let { context ->
                    if (DamagePredicate.RecipientInChosenPair !in trigger.requires) context
                    else context.copy(capturedEntityIds = listOfNotNull(otherChosenPlayer(state, sourceId, event.targetId)))
                }
            )
        )
    }

    private fun observerContext(
        trigger: EventPattern.DealsDamageEvent,
        event: DamageDealtEvent,
        state: GameState
    ): TriggerContext {
        return if (trigger.sourceFilter != null && event.sourceId != null) {
            // The triggering entity is the damage SOURCE (e.g. "a source you
            // control deals damage… exile it"). Still carry the recipient creature's
            // toughness so "equal to that creature's toughness" payoffs (Taii Wakeen)
            // can read it via ContextPropertyKey.TRIGGER_RECIPIENT_TOUGHNESS. When the
            // recipient is a player, also carry it as the triggering player so
            // "…to a player, [that player] …" payoffs (Fear of Burning Alive's
            // "target creature that player controls") resolve Player.TriggeringPlayer
            // to the damaged player rather than the source. The recipient itself stays
            // reachable as EffectTarget.DamageRecipient ("destroy that planeswalker", Zagras).
            TriggerContext(
                triggeringEntityId = event.sourceId,
                damageSourceId = event.sourceId,
                damageRecipientId = event.targetId,
                damageSourceControllerId = event.sourceLastKnown?.controllerId,
                damageSourceSnapshot = event.sourceLastKnown,
                damageRecipientControllerId = event.targetLastKnown?.controllerId,
                triggeringPlayerId = event.targetId.takeIf { it in state.turnOrder },
                damageAmount = event.amount,
                recipientToughnessAtDamage = event.targetToughnessAtDamage
            )
        } else {
            TriggerContext.fromEvent(event)
        }
    }

    /**
     * Detect batch ("one or more") damage observer triggers — `DealsDamageEvent(batch = true)`
     * with ANY binding, e.g. Magmatic Galleon's "Whenever one or more creatures your opponents
     * control are dealt excess noncombat damage, create a Treasure token."
     *
     * Runs once over the whole event batch (CR 603.2c: an ability triggers only once each time
     * its trigger event occurs): a sweeper dealing excess damage to several matching creatures
     * simultaneously fires the trigger once, not once per creature — the over-counting the
     * per-event [detectDamageObserverTriggers] path would produce. Each observer's filters
     * (damageType / recipient / sourceFilter / requireExcess) are evaluated per damage event via
     * the canonical [TriggerMatcher.matchesDealsDamageTrigger]; one matching event suffices.
     *
     * "… deal damage to **a player**" ([Recipient.AnyPlayer]) names one player, so each player damaged
     * is a trigger event of its own: Heroes connecting with two players trigger The Thing, Ben Grimm
     * twice. "… to your opponents" ([Recipient.Opponent], Malcolm, Keen-Eyed Navigator) stays one.
     *
     * `triggeringEntityId` is the first matching recipient of the batch.
     */
    fun detectDamageObserverBatchTriggers(
        state: GameState,
        events: List<EngineGameEvent>,
        triggers: MutableList<PendingTrigger>,
        index: TriggerIndex
    ) {
        val damageEvents = events.filterIsInstance<DamageDealtEvent>()
        if (damageEvents.isEmpty()) return
        for (entry in index.damageObservers) {
            for (ability in entry.abilities) {
                // One batch atom per ability: no wording joins two "one or more … deal damage" events.
                val atom = dealsDamageAtoms(ability)
                    .firstOrNull { it.pattern.batch && it.isObserverIn(DamageObserverBucket.General) } ?: continue
                val trigger = atom.pattern

                val matching = damageEvents.filter { event ->
                    observes(atom.binding, event, entry.entityId) && matcher.matchesDealsDamageTrigger(trigger, event, state, entry.controllerId, entry.entityId)
                }
                val batches = when {
                    trigger.perSource -> matching.groupBy { it.sourceId }.values
                    trigger.recipient == Recipient.AnyPlayer -> matching.groupBy { it.targetId }.values
                    else -> listOf(matching)
                }
                for (batch in batches) {
                    val firstMatching = batch.firstOrNull() ?: continue
                    val players = batch.filter { it.targetIsPlayer }.map { it.targetId }.distinct()
                    // "Those creatures" refers to the sources at damage time, even if they
                    // stop being creatures. Capture battlefield visits so a blink breaks the link.
                    val sources = batch.mapNotNull { it.sourceId }.distinct()
                    triggers.add(
                        PendingTrigger(
                            ability = ability,
                            firedAtom = atom.asTriggerAtom(),
                            sourceId = entry.entityId,
                            sourceName = entry.cardComponent.name,
                            controllerId = entry.controllerId,
                            triggerContext = TriggerContext.fromEvent(firstMatching).copy(
                                damagedPlayerIds = players,
                                capturedEntityIds = sources,
                                capturedObjects = sources.mapNotNull { state.objectRef(it) }
                            )
                        )
                    )
                }
            }
        }
    }

    /**
     * Detect "whenever a [subtype] deals combat damage to a player" triggers.
     * Uses pre-indexed subtype damage observers instead of scanning all battlefield permanents;
     * each is matched and bound exactly as [detectDamageObserverTriggers] would.
     */
    fun detectSubtypeDamageToPlayerTriggers(
        state: GameState,
        event: DamageDealtEvent,
        triggers: MutableList<PendingTrigger>,
        index: TriggerIndex
    ) {
        if (event.sourceId == null) return
        for (entry in index.subtypeDamageObservers) {
            for (ability in entry.abilities) {
                // Matched like every other observer: the full source filter (subtype, "you
                // control", last-known info for a source that died in the exchange), the damage
                // source as the triggering entity — "put a +1/+1 counter on it" (Rakish Heir) —
                // and the damaged player as the triggering player (Boggart Mob's "that player").
                matchDamageObserver(
                    state = state,
                    event = event,
                    triggers = triggers,
                    ability = ability,
                    sourceId = entry.entityId,
                    sourceName = entry.cardComponent.name,
                    controllerId = entry.controllerId,
                    // Only this bucket's own observers: the entity's other damage triggers belong to
                    // the general / to-you paths, which would otherwise fire them a second time.
                    bucket = DamageObserverBucket.SubtypeToPlayer
                )
            }
        }
    }
}

/** One "deals damage" event of a triggered ability, with whose damage it watches. */
internal data class DealsDamageAtom(val pattern: EventPattern.DealsDamageEvent, val binding: TriggerBinding) {
    fun asTriggerAtom() = TriggerAtom(pattern, binding)

    /** Whether this watches damage dealt by others and is filed under [bucket]. */
    fun isObserverIn(bucket: DamageObserverBucket): Boolean =
        (binding == TriggerBinding.ANY || binding == TriggerBinding.OTHER) && damageObserverBucket(pattern) == bucket
}

/**
 * The "deals damage" events of [ability]: its own pattern, or each such atom of a `Triggers.or(...)`
 * ("whenever this enters or deals combat damage to a player"), with the binding that atom has.
 */
internal fun dealsDamageAtoms(ability: TriggeredAbility): List<DealsDamageAtom> =
    dealsDamageAtoms(ability.trigger, ability.binding)

private fun dealsDamageAtoms(trigger: EventPattern, binding: TriggerBinding): List<DealsDamageAtom> = when (trigger) {
    is EventPattern.DealsDamageEvent -> listOf(DealsDamageAtom(trigger, binding))
    is EventPattern.AnyOf -> trigger.events.flatMapIndexed { index, atom ->
        dealsDamageAtoms(atom, trigger.bindingAt(index, binding))
    }
    else -> emptyList()
}

/** Whether [binding] watches damage dealt by others: "a creature …", or "another creature …" when [event] isn't its own. */
private fun observes(binding: TriggerBinding, event: DamageDealtEvent, sourceId: EntityId): Boolean =
    binding == TriggerBinding.ANY || binding == TriggerBinding.OTHER && event.sourceId != sourceId

/** Which detector owns an ANY-bound [EventPattern.DealsDamageEvent] observer. */
internal enum class DamageObserverBucket { ToYou, SubtypeToPlayer, General }

/**
 * Every single-source "… deals damage to you" observer goes to the damage-to-you bucket, with or without a
 * sourceFilter, and only there: that path binds the damage *source* as the triggering entity
 * ("…exile it", Farsight Mask), and routing it to the general observers as well would fire it twice.
 */
internal fun damageObserverBucket(trigger: EventPattern.DealsDamageEvent): DamageObserverBucket {
    if (trigger.batch) return DamageObserverBucket.General
    if (trigger.recipient == Recipient.You) return DamageObserverBucket.ToYou
    val filter = trigger.sourceFilter
    val subtypeCombatToPlayer = trigger.damageType == DamageType.Combat &&
        trigger.recipient == Recipient.AnyPlayer &&
        filter is GameObjectFilter &&
        filter.cardPredicates.any { it is com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasSubtype }
    return if (subtypeCombatToPlayer) DamageObserverBucket.SubtypeToPlayer else DamageObserverBucket.General
}

/** Freeze the counterpart at damage time. The source and its choice can disappear before resolution. */
internal fun otherChosenPlayer(state: GameState, sourceId: EntityId, recipient: EntityId): EntityId? {
    val pair = state.getEntity(sourceId)?.entitiesChoice(ChoiceSlot.PLAYER)?.entityIds ?: return null
    return if (recipient in pair) pair.singleOrNull { it != recipient } else null
}
