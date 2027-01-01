package com.wingedsheep.engine.event

import com.wingedsheep.engine.core.AttackersDeclaredEvent
import com.wingedsheep.engine.core.DamageDealtEvent
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.LifeChangeReason
import com.wingedsheep.engine.core.LifeChangedEvent
import com.wingedsheep.engine.core.SpellCastEvent
import com.wingedsheep.engine.core.SpellCopiedEvent
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.EmblemSourceComponent
import com.wingedsheep.engine.state.components.identity.RoomFaceStatics
import com.wingedsheep.engine.state.components.identity.hasHiddenText
import com.wingedsheep.engine.state.components.stack.EntitySnapshot
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalAttackTriggers
import com.wingedsheep.sdk.scripting.AdditionalCastOrCopyTriggers
import com.wingedsheep.sdk.scripting.AdditionalDamageTriggers
import com.wingedsheep.sdk.scripting.AdditionalDeathTriggers
import com.wingedsheep.sdk.scripting.AdditionalETBOrLTBTriggers
import com.wingedsheep.sdk.scripting.AdditionalLifeGainTriggers
import com.wingedsheep.sdk.scripting.BattlefieldDirection
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.TriggerBinding
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.text.applyTextReplacement

/**
 * "If [something happening] causes a triggered ability of a permanent you control to trigger, that
 * ability triggers an additional time" (CR 603.2d): Panharmonicon, Isshin, Teysa Karlov, Veyran,
 * Felix Five-Boots, Dr. Beverly Crusher.
 *
 * They differ only in what happened, so each kind answers two questions: what in this batch of events
 * is a cause for it, and whether a trigger fired because of one. Everything else is shared:
 *
 *  - The trigger is judged by the event it fired on ([PendingTrigger.firedPattern]), so "when this
 *    enters or dies" counts as an enters ability for its entry and as a dies ability for its death.
 *  - One trigger gets one extra firing per doubler, however many causes it stands for ("one or more
 *    creatures enter"). Doublers add up, they don't multiply: two make an ability trigger three times.
 *  - It must be the ability of a permanent its controller controls: one on the battlefield, or one that
 *    left it in this same batch (CR 603.10a). An emblem isn't a permanent (CR 114.5), nor is a card
 *    in a graveyard, and a delayed triggered ability isn't one the permanent that made it has. Only The
 *    Masamune also names emblems.
 */
internal class CausedTriggerDoublers(
    private val cardRegistry: CardRegistry,
    private val predicateEvaluator: PredicateEvaluator,
    private val conditionEvaluator: ConditionEvaluator,
    private val matcher: TriggerMatcher,
) {
    private class Doubler(
        val ability: StaticAbility,
        val sourceId: EntityId,
        val controllerId: EntityId,
        /** What it is attached to, or was as it left. */
        val attachedTo: EntityId?,
        /** Set for one that left the battlefield in this batch: it still doubles what it was there for. */
        val departure: ZoneChangeEvent? = null,
    ) {
        val context get() = PredicateContext(controllerId = controllerId, sourceId = sourceId)
    }

    private class Batch(
        val state: GameState,
        /** The events, with an entrant that is gone carrying the snapshot it left with. */
        val departed: DepartedEntryObservers,
    ) {
        val events: List<GameEvent> = departed.events
        val battlefield: Set<EntityId> = state.getBattlefield().toSet()
        val departures: List<ZoneChangeEvent> = events.filterIsInstance<ZoneChangeEvent>()
            .filter { it.isBattlefieldDeparture && it.entityId !in battlefield }
        val lastKnown: Map<EntityId, EntitySnapshot?> = departures.associate { it.entityId to it.lastKnown }
    }

    /** One more copy of each of [triggers] for every doubler that applies to it. */
    fun extraFirings(state: GameState, departed: DepartedEntryObservers, triggers: List<PendingTrigger>): List<PendingTrigger> {
        if (triggers.isEmpty() || departed.events.none(::canBeCause)) return emptyList()
        val batch = Batch(state, departed)
        return doublers(batch).flatMap { doubler ->
            val isCaused = causedBy(batch, doubler) ?: return@flatMap emptyList()
            triggers.filter { it.controllerId == doubler.controllerId && inScope(batch, doubler, it) && isCaused(it) }
        }
    }

    private fun canBeCause(event: GameEvent): Boolean = when (event) {
        is ZoneChangeEvent -> event.toZone == Zone.BATTLEFIELD || event.isBattlefieldDeparture
        is AttackersDeclaredEvent, is SpellCastEvent, is SpellCopiedEvent, is DamageDealtEvent -> true
        is LifeChangedEvent -> event.reason == LifeChangeReason.LIFE_GAIN
        else -> false
    }

    private fun doublers(batch: Batch): List<Doubler> {
        val state = batch.state
        val projected = state.projectedState
        val found = mutableListOf<Doubler>()
        fun add(
            abilities: List<StaticAbility>, sourceId: EntityId, controllerId: EntityId, attachedTo: EntityId?,
            departure: ZoneChangeEvent? = null,
        ) {
            for (printed in abilities) {
                val ability = if (printed is ConditionalStaticAbility) printed.ability else printed
                if (!isDoubler(ability)) continue
                if (printed is ConditionalStaticAbility && !conditionEvaluator.evaluate(
                        state, printed.condition,
                        EffectContext(sourceId = sourceId, controllerId = controllerId, lastKnownSourceSnapshot = departure?.lastKnown)
                    )
                ) continue
                found += Doubler(ability, sourceId, controllerId, attachedTo, departure)
            }
        }
        for (id in projected.staticAbilityHolders(state, cardRegistry)) {
            val container = state.getEntity(id) ?: continue
            val card = container.get<CardComponent>() ?: continue
            if (container.hasHiddenText || projected.hasLostAllAbilities(id)) continue
            val controllerId = projected.getController(id) ?: continue
            val definition = cardRegistry.getCard(card.cardDefinitionId) ?: continue
            add(
                RoomFaceStatics.activeStaticAbilities(state, id, container, definition), id, controllerId,
                container.get<AttachedToComponent>()?.targetId,
            )
        }
        for (departure in batch.departures) {
            val was = departure.lastKnown ?: continue
            if (was.lostAllAbilities || was.hadHiddenText) continue
            val definition = was.cardDefinitionId?.let(cardRegistry::getCard) ?: continue
            add(
                definition.script.effectiveStaticAbilities(null).applyTextReplacement(was.textChanges),
                departure.entityId, was.controllerId ?: departure.ownerId, was.attachedTo, departure,
            )
        }
        return found
    }

    private fun isDoubler(ability: StaticAbility): Boolean = when (ability) {
        is AdditionalETBOrLTBTriggers, is AdditionalDeathTriggers, is AdditionalAttackTriggers,
        is AdditionalCastOrCopyTriggers, is AdditionalDamageTriggers, is AdditionalLifeGainTriggers -> true
        else -> false
    }

    /** Whether [trigger] is an ability of the permanents [doubler] is about. */
    private fun inScope(batch: Batch, doubler: Doubler, trigger: PendingTrigger): Boolean {
        val source = trigger.sourceId
        val onBattlefield = source in batch.battlefield
        val was = batch.lastKnown[source]
        // A permanent's own "when this dies" is its ability wherever it says it triggers from, and a card
        // in a graveyard that left the battlefield in this batch may have others that work only there.
        val ofPermanent = (onBattlefield || source in batch.lastKnown) &&
            (Zone.BATTLEFIELD in trigger.ability.activeZones || source in departureCauses(trigger)) &&
            batch.state.globalGrantedTriggeredAbilities.none { it.sourceId == source && it.ability.id == trigger.ability.id }
        val ability = doubler.ability as? AdditionalDeathTriggers ?: return ofPermanent
        val controlled = ability.permanentsYouControl
        return ability.includeEmblems && isEmblemOwnedBy(batch.state, source, doubler.controllerId) ||
            // The creature may have died carrying this Equipment (its own dies trigger).
            ability.attachedCreature && (source == doubler.attachedTo || doubler.sourceId in was?.attachmentIds.orEmpty()) ||
            controlled != null && ofPermanent && when {
                controlled == GameObjectFilter.Any -> true
                onBattlefield -> predicateEvaluator.matches(batch.state, batch.state.projectedState, source, controlled, doubler.context)
                else -> was != null && predicateEvaluator.matchesSnapshot(batch.state, was, controlled, doubler.context)
            }
    }

    private fun isEmblemOwnedBy(state: GameState, id: EntityId, playerId: EntityId): Boolean {
        val container = state.getEntity(id) ?: return false
        return container.has<EmblemSourceComponent>() && container.get<ControllerComponent>()?.playerId == playerId
    }

    /** The test for "fired because of a cause [doubler] names", or null when this batch holds no such cause. */
    private fun causedBy(batch: Batch, doubler: Doubler): ((PendingTrigger) -> Boolean)? = when (val ability = doubler.ability) {
        is AdditionalETBOrLTBTriggers -> crossings(batch, doubler, ability)
        is AdditionalDeathTriggers -> deaths(batch, doubler)
        is AdditionalAttackTriggers -> attacks(batch, doubler, ability)
        is AdditionalCastOrCopyTriggers -> casts(batch, doubler, ability)
        is AdditionalDamageTriggers -> damage(batch, doubler, ability)
        is AdditionalLifeGainTriggers -> lifeGain(batch, doubler)
        else -> null
    }

    // ---- entering and leaving ---------------------------------------------------------------------

    private fun crossings(batch: Batch, doubler: Doubler, ability: AdditionalETBOrLTBTriggers): ((PendingTrigger) -> Boolean)? {
        val projected = batch.state.projectedState
        val visit = doubler.departure?.let { left -> batch.departed.visits.firstOrNull { it.departure === left } }
        val entered = if (BattlefieldDirection.ENTERING !in ability.directions) emptySet() else
            batch.events.withIndex().filter { (index, event) ->
                event is ZoneChangeEvent && event.toZone == Zone.BATTLEFIELD &&
                    (doubler.departure == null || visit?.saw(index, event) == true) &&
                    (!ability.mustBeYouControl || doubler.controllerId ==
                        (event.lastKnown?.controllerId ?: projected.getController(event.entityId) ?: event.ownerId)) &&
                    (ability.filter == GameObjectFilter.Any || (event.lastKnown
                        ?.let { predicateEvaluator.matchesSnapshot(batch.state, it, ability.filter, doubler.context, Zone.BATTLEFIELD) }
                        ?: predicateEvaluator.matches(batch.state, projected, event.entityId, ability.filter, doubler.context)))
            }.mapTo(HashSet()) { (it.value as ZoneChangeEvent).entityId }
        val left = if (BattlefieldDirection.LEAVING !in ability.directions) emptySet() else
            leavingWhile(batch, doubler).filter { event ->
                (!ability.mustBeYouControl || doubler.controllerId == (event.lastKnown?.controllerId ?: event.ownerId)) &&
                    (ability.filter == GameObjectFilter.Any || matchedAsItLeft(batch.state, event, ability.filter, doubler.context))
            }.mapTo(HashSet()) { it.entityId }
        if (entered.isEmpty() && left.isEmpty()) return null
        return { trigger -> entryCauses(trigger).any { it in entered } || departureCauses(trigger).any { it in left } }
    }

    private fun deaths(batch: Batch, doubler: Doubler): ((PendingTrigger) -> Boolean)? {
        // By last-known type line: an animated land that dies counts (CR 700.4).
        val died = leavingWhile(batch, doubler)
            .filter { it.toZone == Zone.GRAVEYARD && it.lastKnown?.typeLine?.isCreature == true }
            .mapTo(HashSet()) { it.entityId }
        return if (died.isEmpty()) null else { trigger -> departureCauses(trigger).any { it in died } }
    }

    /**
     * What left the battlefield while [doubler] was on it. One that left too still counts for what left
     * with it, itself included (Gandalf the White, Teysa Karlov and Drivnod rulings), or before it.
     */
    private fun leavingWhile(batch: Batch, doubler: Doubler): List<ZoneChangeEvent> {
        val all = batch.events.filterIsInstance<ZoneChangeEvent>().filter { it.isBattlefieldDeparture && it.toZone != Zone.BATTLEFIELD }
        val own = doubler.departure ?: return all
        val leftAt = all.indexOfFirst { it === own }
        return all.filterIndexed { index, event -> index <= leftAt || leftTogether(own, event) }
    }

    /**
     * Whether what left in [event] matches [filter] as it last existed on the battlefield (CR 603.10a).
     * The card in the graveyard has lost what continuous effects gave it, and a token may be gone.
     */
    private fun matchedAsItLeft(state: GameState, event: ZoneChangeEvent, filter: GameObjectFilter, context: PredicateContext): Boolean {
        val typeLine = event.lastKnown?.typeLine
        val existing = state.getEntity(event.entityId)
        val card = existing?.get<CardComponent>()?.let { it.copy(typeLine = typeLine ?: it.typeLine) }
            ?: CardComponent(
                cardDefinitionId = event.lastKnown?.cardDefinitionId ?: event.entityName,
                name = event.entityName,
                manaCost = ManaCost.ZERO,
                typeLine = typeLine ?: return false,
            )
        val asItWas = state.withEntity(event.entityId, (existing ?: ComponentContainer.EMPTY).withComponent(card))
        return predicateEvaluator.matches(asItWas, state.projectedState, event.entityId, filter, context)
    }

    /** The permanents whose entering made [trigger] trigger; none for a trigger on anything else. */
    private fun entryCauses(trigger: PendingTrigger): List<EntityId> = when {
        !trigger.isEntryCaused() -> emptyList()
        // Creating tokens is an event of its own (CR 111.13), as it is for "whenever you create a token".
        (trigger.firedPattern as? EventPattern.PermanentsEnteredEvent)?.createdOnly == true -> emptyList()
        trigger.firedPattern is EventPattern.PermanentsEnteredEvent -> trigger.triggerContext.capturedEntityIds.orEmpty()
        else -> listOfNotNull(trigger.triggerContext.triggeringEntityId)
    }

    /**
     * The permanents whose leaving the battlefield made [trigger] trigger. An ability about what made
     * them leave, such as "whenever you sacrifice a creature", isn't about their leaving (rulings).
     */
    private fun departureCauses(trigger: PendingTrigger): List<EntityId> {
        val pattern = trigger.firedPattern
        return when {
            pattern is EventPattern.CreaturesYouControlDiedEvent || pattern is EventPattern.LeaveBattlefieldWithoutDyingEvent ->
                trigger.batchCauseIds.orEmpty()
            pattern is EventPattern.ZoneChangeEvent && pattern.from == Zone.BATTLEFIELD ||
                pattern is EventPattern.CreatureDealtDamageBySourceDiesEvent ->
                listOfNotNull(trigger.triggerContext.triggeringEntityId)
            else -> emptyList()
        }
    }

    // ---- attacking, casting, damage and life ------------------------------------------------------

    /** What happened while [doubler] was on the battlefield: one sacrificed first misses what came of it. */
    private fun eventsSeenBy(batch: Batch, doubler: Doubler): List<GameEvent> {
        val left = doubler.departure ?: return batch.events
        return batch.events.subList(0, batch.events.indexOfFirst { it === left })
    }

    private fun attacks(batch: Batch, doubler: Doubler, ability: AdditionalAttackTriggers): ((PendingTrigger) -> Boolean)? {
        val causes = eventsSeenBy(batch, doubler).filterIsInstance<AttackersDeclaredEvent>().flatMap { it.attackers }.filter {
            ability.attackerFilter == GameObjectFilter.Any ||
                predicateEvaluator.matches(batch.state, batch.state.projectedState, it, ability.attackerFilter, doubler.context)
        }.toSet()
        if (causes.isEmpty()) return null
        return { trigger ->
            val context = trigger.triggerContext
            when (val pattern = trigger.firedPattern) {
                is EventPattern.AttackEvent -> {
                    val attacker = context.triggeringEntityId
                        ?: trigger.sourceId.takeIf { trigger.firedBinding == TriggerBinding.SELF }
                    attacker == null || attacker in causes
                }
                // The attack as a whole caused it: by the creatures it names, when it names them.
                is EventPattern.YouAttackEvent, is EventPattern.CreaturesAttackYourOpponentEvent ->
                    context.capturedEntityIds.isNullOrEmpty() || context.capturedEntityIds.any { it in causes }
                // "… and aren't blocked" waits for blocks, so it isn't the attacking that causes it.
                is EventPattern.CreaturesAttackYouEvent -> !pattern.unblocked &&
                    (context.capturedEntityIds.isNullOrEmpty() || context.capturedEntityIds.any { it in causes })
                else -> false
            }
        }
    }

    private fun casts(batch: Batch, doubler: Doubler, ability: AdditionalCastOrCopyTriggers): ((PendingTrigger) -> Boolean)? {
        val causes = eventsSeenBy(batch, doubler).mapNotNull { event ->
            when (event) {
                is SpellCastEvent -> event.spellEntityId.takeIf { event.casterId == doubler.controllerId }
                is SpellCopiedEvent -> event.copyEntityId.takeIf { event.controllerId == doubler.controllerId }
                else -> null
            }
        }.filter {
            predicateEvaluator.matches(batch.state, batch.state.projectedState, it, ability.spellFilter, doubler.context)
        }.toSet()
        if (causes.isEmpty()) return null
        return { trigger ->
            when (trigger.firedPattern) {
                is EventPattern.SpellCastEvent, is EventPattern.SpellCopiedEvent, is EventPattern.NthSpellCastEvent ->
                    trigger.triggerContext.triggeringEntityId in causes
                else -> false
            }
        }
    }

    private fun damage(batch: Batch, doubler: Doubler, ability: AdditionalDamageTriggers): ((PendingTrigger) -> Boolean)? {
        val state = batch.state
        val causes = eventsSeenBy(batch, doubler).filterIsInstance<DamageDealtEvent>().filter { hit ->
            matcher.matchesDamageType(ability.damageType, hit) &&
                (ability.sourceFilter == null || hit.sourceId != null) &&
                matcher.matchesDamageSourceFilter(ability.sourceFilter, hit, state, doubler.controllerId, doubler.sourceId) &&
                predicateEvaluator.matchesRecipient(
                    state, state.projectedState, hit.targetId, ability.recipient, doubler.context, lastKnown = hit.targetLastKnown,
                )
        }
        return if (causes.isEmpty()) null else { trigger -> causes.any { raisedByDamage(state, trigger, it) } }
    }

    /**
     * Whether [hit] is (part of) the damage event that raised [trigger]; false for anything but a
     * damage trigger. A trigger that stands for several simultaneous hits is matched against each of
     * them, not just the one its context names.
     */
    private fun raisedByDamage(state: GameState, trigger: PendingTrigger, hit: DamageDealtEvent): Boolean {
        val context = trigger.triggerContext
        val sources = context.capturedEntityIds.orEmpty().ifEmpty { listOfNotNull(context.triggeringEntityId) }
        return when (val event = trigger.firedPattern) {
            is EventPattern.OneOrMoreDealCombatDamageToPlayerEvent -> hit.isCombatDamage && hit.sourceId in sources &&
                if (event.toOneOrMorePlayers) hit.targetId in context.damagedPlayerIds.orEmpty()
                // The "or battle" firing names no player.
                else hit.targetId.takeIf { it in state.turnOrder } == context.triggeringPlayerId
            is EventPattern.OneOrMoreDealCombatDamageToYouEvent -> hit.isCombatDamage && hit.sourceId in sources &&
                hit.targetId == (context.damageRecipientId ?: trigger.controllerId)
            EventPattern.OpponentsDealtCombatDamageEvent ->
                hit.isCombatDamage && state.isOpponentOf(hit.targetId, trigger.controllerId)
            is EventPattern.DealsDamageEvent -> when {
                event.batch -> matcher.matchesDealsDamageTrigger(event, hit, state, trigger.controllerId, trigger.sourceId) &&
                    (trigger.firedBinding != TriggerBinding.SELF || hit.sourceId == trigger.sourceId)
                context.damageSourceId != hit.sourceId -> false
                else -> event.recipient == Recipient.Any || hit.targetId == context.damageRecipientId
            }
            is EventPattern.DamageReceivedEvent -> hit.targetId == context.damageRecipientId &&
                (event.source == null || hit.sourceId == context.damageSourceId)
            else -> context.damageRecipientId == hit.targetId && context.damageSourceId == hit.sourceId
        }
    }

    private fun lifeGain(batch: Batch, doubler: Doubler): ((PendingTrigger) -> Boolean)? {
        val gained = eventsSeenBy(batch, doubler).any {
            it is LifeChangedEvent && it.reason == LifeChangeReason.LIFE_GAIN && it.playerId == doubler.controllerId
        }
        if (!gained) return null
        return { it.firedPattern is EventPattern.LifeGainEvent && it.triggerContext.triggeringPlayerId == doubler.controllerId }
    }
}
