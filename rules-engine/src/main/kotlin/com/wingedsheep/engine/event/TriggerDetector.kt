package com.wingedsheep.engine.event

import com.wingedsheep.engine.state.components.identity.hasHiddenText
import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.engine.state.components.identity.withTextChangesOf
import com.wingedsheep.engine.state.components.stack.isFaceDownObject
import com.wingedsheep.engine.mechanics.monarch.MonarchService
import com.wingedsheep.engine.state.components.player.CardsPutIntoGraveyardThisTurnComponent
import com.wingedsheep.engine.core.ClassLevelChangedEvent
import com.wingedsheep.engine.core.CountersAddedEvent
import com.wingedsheep.engine.core.AttackersDeclaredEvent
import com.wingedsheep.engine.core.BecomesTargetEvent
import com.wingedsheep.engine.core.CardCycledEvent
import com.wingedsheep.engine.core.CardExiledWithMadnessEvent
import com.wingedsheep.engine.core.CardRevealedForMiracleEvent
import com.wingedsheep.engine.core.CardPlottedEvent
import com.wingedsheep.engine.core.CardsDiscardedEvent
import com.wingedsheep.engine.core.CardsDrawnEvent
import com.wingedsheep.engine.core.StepChangedEvent
import com.wingedsheep.engine.core.TappedEvent
import com.wingedsheep.engine.core.UntappedEvent
import com.wingedsheep.engine.core.ControlChangedEvent
import com.wingedsheep.engine.core.DoorUnlockedEvent
import com.wingedsheep.engine.core.CreatureFoughtEvent
import com.wingedsheep.engine.core.DamageDealtEvent
import com.wingedsheep.engine.core.PermanentsSacrificedEvent
import com.wingedsheep.engine.core.PhasedOutEvent
import com.wingedsheep.engine.core.PhasedInEvent
import com.wingedsheep.engine.state.components.battlefield.PhasedOutComponent
import com.wingedsheep.engine.core.ReflexiveAbilityTriggeredEvent
import com.wingedsheep.engine.core.SpellCastEvent
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.core.GameEvent as EngineGameEvent
import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.nameVisibleToAll
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.ClassLevelComponent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.combat.BlockingComponent
import com.wingedsheep.engine.state.components.battlefield.TriggeredAbilityFiredEverComponent
import com.wingedsheep.engine.state.components.battlefield.TriggeredAbilityFiredThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.EmblemSourceComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.PlayWithFixedAlternativeManaCostComponent
import com.wingedsheep.engine.state.components.identity.MadnessComponent
import com.wingedsheep.engine.state.components.identity.MadnessExiledComponent
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.engine.state.components.stack.EntitySnapshot
import com.wingedsheep.sdk.scripting.SuppressZoneChangeTriggers
import com.wingedsheep.sdk.scripting.ZoneChangeTriggerCause
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.engine.state.components.identity.RoomComponent
import com.wingedsheep.engine.state.components.identity.RoomFaceId
import com.wingedsheep.engine.state.components.identity.RoomFaceStatics
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.state.components.identity.isCopyOfSpell
import com.wingedsheep.engine.state.components.identity.OwnerComponent
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.engine.core.LifeChangeReason
import com.wingedsheep.engine.core.LifeChangedEvent
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.predicates.evaluateWith
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.targets.TargetChooser
import com.wingedsheep.sdk.serialization.ScriptTreeWalker

/**
 * Detects triggered abilities that should fire based on game events.
 *
 * Triggers are returned in APNAP (Active Player, Non-Active Player) order for
 * proper stack placement.
 *
 * Delegates to focused sub-detectors for specific trigger categories:
 * - [DeathAndLeaveTriggerDetector] — dies/leaves-battlefield triggers
 * - [DamageTriggerDetector] — damage source/received triggers
 * - [AttachmentTriggerDetector] — aura/equipment triggers
 */
class TriggerDetector(
    private val cardRegistry: CardRegistry,
    private val abilityRegistry: AbilityRegistry = AbilityRegistry(),
    private val predicateEvaluator: PredicateEvaluator,
    private val conditionEvaluator: ConditionEvaluator
) {
    private val matcher = TriggerMatcher(predicateEvaluator, conditionEvaluator)
    private val abilityResolver = TriggerAbilityResolver(cardRegistry, abilityRegistry, predicateEvaluator = predicateEvaluator)
    private val deathAndLeaveDetector = DeathAndLeaveTriggerDetector(abilityResolver, matcher)
    private val damageDetector = DamageTriggerDetector(abilityResolver, matcher)
    private val attachmentDetector = AttachmentTriggerDetector(abilityResolver, matcher)
    private val sourceTriggerDoublers = SourceTriggerDoublers(cardRegistry, predicateEvaluator, conditionEvaluator)

    /**
     * File an ANY-bound [EventPattern.DealsDamageEvent] observer under the damage-observer index it
     * belongs to. The generic [TriggerMatcher.matchesTrigger] returns `false` for every damage
     * pattern, so an observer that isn't filed here never fires — which is why the non-battlefield
     * pass files graveyard- and command-zone observers here too (Bloodfeather Phoenix: "whenever an
     * instant or sorcery spell you control deals damage to an opponent or battle, … return this card
     * from your graveyard").
     */
    private fun indexDamageObserver(
        ability: TriggeredAbility,
        entry: TriggerIndex.IndexedEntity,
        damageToYou: MutableList<TriggerIndex.IndexedEntity>,
        subtypeDmg: MutableList<TriggerIndex.IndexedEntity>,
        damageObs: MutableList<TriggerIndex.IndexedEntity>,
    ) {
        val trigger = ability.trigger
        if (trigger !is EventPattern.DealsDamageEvent || ability.binding != TriggerBinding.ANY && ability.binding != TriggerBinding.OTHER) return
        // Every "… deals damage to you" observer goes to the damage-to-you index,
        // with or without a sourceFilter, and only there: that path binds the
        // damage *source* as the triggering entity ("…exile it", Farsight Mask), and
        // routing it to the general observers as well would fire it twice.
        val list = when (damageObserverBucket(trigger)) {
            DamageObserverBucket.ToYou -> damageToYou
            DamageObserverBucket.SubtypeToPlayer -> subtypeDmg
            DamageObserverBucket.General -> damageObs
        }
        // An entity is filed once per bucket; each consumer walks every ability on the entry but
        // only acts on the abilities [damageObserverBucket] assigns to its own bucket.
        if (list.none { it === entry }) list.add(entry)
    }

    /** The trigger index of [state], for a caller that detects several kinds of trigger in it. */
    fun indexTriggers(state: GameState): TriggerIndex = buildTriggerIndex(state)

    /**
     * Build a trigger index for the current game state.
     *
     * Pre-scans all battlefield permanents once, categorizing each entity by the
     * engine event types its triggers respond to. This replaces O(N) battlefield
     * scans per event with O(1) lookups into pre-built buckets.
     *
     * Also pre-computes:
     * - Aura entities indexed by their attachment targets
     * - Grant providers, ward grants, ward suppressors and attachments-by-target, via
     *   [BattlefieldStaticsIndex] — one walk that every per-entity ability resolution reads
     * - Damage observer trigger lists for specialized detection methods
     *
     * [graveyardAbilitiesLostAt] builds the index as of before a source of "Cards in graveyards lose
     * all abilities" (Yixlid Jailer) with that timestamp left the battlefield, and
     * [departedTriggerGrants] lends the battlefield the trigger grants of granters that have left
     * since — see [detectTriggers].
     */
    private fun buildTriggerIndex(
        state: GameState,
        graveyardAbilitiesLostAt: Long? = state.projectedState.graveyardAbilitiesLostAt,
        departedTriggerGrants: List<TriggerIndex.GrantProviderEntry> = emptyList(),
    ): TriggerIndex {
        val projected = state.projectedState

        // Phase 1: One walk for every battlefield-wide fact the per-entity ability resolution below
        // needs — the grant providers it already collected, plus the ward grants, ward suppressors
        // and attachments-by-target that each of the N calls used to re-scan for individually
        // (see BattlefieldStaticsIndex).
        val statics = BattlefieldStaticsIndex.build(state, cardRegistry, predicateEvaluator = predicateEvaluator)
            .withTriggerGrantProviders(departedTriggerGrants)

        // Phase 2: Index each battlefield entity by trigger categories
        val categoryMap = HashMap<TriggerCategory, MutableList<TriggerIndex.IndexedEntity>>()
        val auraMap = HashMap<EntityId, MutableList<TriggerIndex.IndexedEntity>>()
        val damageToYou = mutableListOf<TriggerIndex.IndexedEntity>()
        val subtypeDmg = mutableListOf<TriggerIndex.IndexedEntity>()
        val damageObs = mutableListOf<TriggerIndex.IndexedEntity>()
        val deathTrackers = mutableListOf<TriggerIndex.IndexedEntity>()

        for (entityId in state.abilitySources()) {
            val container = state.getEntity(entityId) ?: continue
            val cardComponent = container.get<CardComponent>() ?: continue
            val controllerId = projected.getController(entityId) ?: continue

            val abilities = abilityResolver.getTriggeredAbilities(
                entityId, cardComponent.cardDefinitionId, state, statics
            )
            if (abilities.isEmpty() && container.get<AttachedToComponent>() == null) continue

            val entry = TriggerIndex.IndexedEntity(entityId, cardComponent, controllerId, abilities)
            // The damage-observer consumers walk every ability on the entry, so file a copy holding
            // only the battlefield-functioning ones — otherwise a graveyard-only damage trigger
            // (Bloodfeather Phoenix) would fire from the battlefield beside a battlefield one.
            val battlefieldEntry by lazy { entry.copy(abilities = abilities.filter { Zone.BATTLEFIELD in it.activeZones }) }

            // Categorize by event types this entity's triggers respond to
            val entityCategories = mutableSetOf<TriggerCategory>()
            for (ability in abilities) {
                if (Zone.BATTLEFIELD in ability.activeZones) {
                    entityCategories.addAll(TriggerIndex.triggerToCategories(ability.trigger, ability.binding))

                    indexDamageObserver(ability, battlefieldEntry, damageToYou, subtypeDmg, damageObs)

                    val trigger = ability.trigger
                    // Index creature-dealt-damage-dies triggers
                    // Once per permanent: the consumer walks every ability on the entry, so two
                    // copies of the ability (two Vampiric Slivers' grants) must not file it twice.
                    if (trigger is EventPattern.CreatureDealtDamageBySourceDiesEvent && deathTrackers.none { it === entry }) {
                        deathTrackers.add(entry)
                    }
                }
            }
            for (cat in entityCategories) {
                categoryMap.getOrPut(cat) { mutableListOf() }.add(entry)
            }

            // Index auras by attachment target
            val attachedTo = container.get<AttachedToComponent>()?.targetId
            if (attachedTo != null) {
                auraMap.getOrPut(attachedTo) { mutableListOf() }.add(entry)
            }
        }

        // Phase 3: Index cards in the non-battlefield zones whose abilities function from that zone
        // (CR 113.6b). The per-event and step passes walk [TriggerIndex.outsideBattlefield]. The
        // category buckets take only the batch / observer categories that are consumed exclusively by
        // the dedicated detectors (see TriggerIndex.NON_BATTLEFIELD_BATCH_CATEGORIES). These shapes are
        // skipped by the per-event zone pass (TriggerMatcher returns false for them), so they
        // would otherwise never fire from outside the battlefield. Enables graveyard-active
        // recursion triggers like Killian's Confidence, and the batch-shaped eminence abilities.
        // Damage observers join the same observer lists the battlefield pass fills, for the same
        // reason — the per-event matcher never matches a DealsDamageEvent (Bloodfeather Phoenix).
        val outsideBattlefield = mutableListOf<TriggerIndex.IndexedEntity>()
        for (zone in NON_BATTLEFIELD_ACTIVE_ZONES) {
            for (playerId in state.turnOrder) {
                for (entityId in state.getZone(playerId, zone)) {
                    val container = state.getEntity(entityId) ?: continue
                    val cardComponent = container.get<CardComponent>() ?: continue
                    // Only the abilities that function from this zone: a battlefield-only trigger
                    // must not fire from the graveyard beside a graveyard one.
                    val lostAt = graveyardAbilitiesLostAt.takeIf { zone == Zone.GRAVEYARD }
                    val abilities = abilityResolver.getTriggeredAbilities(
                        entityId, cardComponent.cardDefinitionId, state, statics,
                        // A card exiled face down has no printed abilities (CR 406.3a), and under
                        // "Cards in graveyards lose all abilities" (Yixlid Jailer) neither does a
                        // graveyard card — "put into a graveyard from anywhere" doesn't look back.
                        ownAbilities = lostAt == null && (zone == Zone.GRAVEYARD || !container.hasHiddenText),
                    ).filter { zone in it.activeZones && (lostAt == null || !grantLostInGraveyard(state, entityId, it, lostAt)) }
                    if (abilities.isEmpty()) continue
                    // The controller of a card outside the battlefield is its owner.
                    val ownerId = cardComponent.ownerId
                        ?: container.get<OwnerComponent>()?.playerId
                        ?: playerId
                    val entry = TriggerIndex.IndexedEntity(entityId, cardComponent, ownerId, abilities)
                    outsideBattlefield.add(entry)
                    val entityCategories = mutableSetOf<TriggerCategory>()
                    for (ability in abilities) {
                        indexDamageObserver(ability, entry, damageToYou, subtypeDmg, damageObs)
                        for (cat in TriggerIndex.triggerToCategories(ability.trigger, ability.binding)) {
                            if (cat in TriggerIndex.NON_BATTLEFIELD_BATCH_CATEGORIES) entityCategories.add(cat)
                        }
                    }
                    for (cat in entityCategories) {
                        categoryMap.getOrPut(cat) { mutableListOf() }.add(entry)
                    }
                }
            }
        }

        return TriggerIndex(
            byCategory = categoryMap,
            aurasByTarget = auraMap,
            grantProviders = statics.triggerGrantProviders,
            statics = statics,
            damageToYouObservers = damageToYou,
            subtypeDamageObservers = subtypeDmg,
            damageObservers = damageObs,
            creatureDamageDeathTrackers = deathTrackers,
            outsideBattlefield = outsideBattlefield,
        )
    }

    /**
     * The battlefield-wide trigger grants a granter that [eventIndex]'s departure took off the
     * battlefield was handing out ([LookBackGrants.providedTriggerGrants]), as provider entries.
     * [event] is the simultaneous event it left in ([LookBackGrants.event]).
     */
    private class DepartedTriggerGrants(
        val eventIndex: Int,
        val event: Long?,
        val grants: List<TriggerIndex.GrantProviderEntry>,
    ) {
        /**
         * Whether the granter was still on the battlefield for [other], the batch's event at
         * [otherIndex]: it happened before the granter left, or it is a departure in the same
         * simultaneous event, which looks back to before both (CR 603.10a).
         */
        fun presentAt(otherIndex: Int, other: EngineGameEvent): Boolean {
            if (otherIndex <= eventIndex) return true
            if (other !is ZoneChangeEvent || !other.isBattlefieldDeparture) return false
            // A departure that doesn't say which event it was part of is taken as simultaneous.
            val otherEvent = other.lastKnown?.lookBackGrants?.event ?: return true
            return event == null || otherEvent == event
        }
    }

    private fun departedTriggerGrants(state: GameState, events: List<EngineGameEvent>): List<DepartedTriggerGrants> {
        var result: MutableList<DepartedTriggerGrants>? = null
        for ((i, event) in events.withIndex()) {
            if (event !is ZoneChangeEvent || !event.isBattlefieldDeparture) continue
            val lastKnown = event.lastKnown ?: continue
            val lookBack = lastKnown.lookBackGrants ?: continue
            if (lookBack.providedTriggerGrants.isEmpty()) continue
            // Back on the battlefield already (a blink): the returned object's grants are live.
            if (event.entityId in state.getBattlefield()) continue
            val controllerId = lastKnown.controllerId ?: event.ownerId
            val departed = TriggerIndex.DepartedGranter(
                layerTimestamp = lookBack.providedAt ?: continue,
                generation = event.oldObject?.generation,
            )
            (result ?: mutableListOf<DepartedTriggerGrants>().also { result = it }).add(
                DepartedTriggerGrants(
                    eventIndex = i,
                    event = lookBack.event,
                    grants = lookBack.providedTriggerGrants.map {
                        TriggerIndex.GrantProviderEntry(it, controllerId, event.entityId, departed)
                    },
                )
            )
        }
        return result ?: emptyList()
    }

    /**
     * Detect all triggers that should fire based on the given events.
     *
     * @param state The current game state
     * @param events The events that occurred
     * @return List of pending triggers in APNAP order
     */
    fun detectTriggers(
        state: GameState,
        events: List<EngineGameEvent>,
        /** [indexTriggers] of this [state], when the caller already has it. */
        prebuiltIndex: TriggerIndex? = null,
    ): List<PendingTrigger> {
        // Every pass below reads the events; without any, building the index would be wasted work.
        if (events.isEmpty()) return emptyList()
        val index = prebuiltIndex ?: buildTriggerIndex(state)
        val triggers = mutableListOf<PendingTrigger>()
        // Slot in [triggers] of each trigger a later simultaneous event of this batch folds into,
        // keyed by ability instance — see [foldSimultaneousEvents].
        val foldedSlots = mutableMapOf<List<Any?>, Int>()
        // Which simultaneous damage event of this batch the current event belongs to.
        var damageInstruction = 0
        // Permanents this batch took off the battlefield, by entity: a damage source killed by the
        // same combat damage it dealt (the turn manager applies that step's state-based actions
        // before triggers are detected) is read as it last existed there (CR 603.10, 608.2h).
        val battlefieldDepartures = events.asSequence().filterIsInstance<ZoneChangeEvent>()
            .filter { it.isBattlefieldDeparture }.associateBy { it.entityId }
        // Those same departures, narrowed as the batch is walked: a source that had already left when
        // it dealt damage ("sacrifice this, then it deals …") wasn't there to trigger (CR 113.6).
        val leftSoFar = mutableSetOf<EntityId>()

        // The exploit event follows its sacrifice. Bind it to the departure so the dies
        // trigger can resolve both its ordinary effect and the exploit bonus together.
        val exploits = events.asSequence().filterIsInstance<com.wingedsheep.engine.core.ExploitedEvent>()
            .filter { it.exploiterIsCurrent }
            .associateBy { it.sacrificedId }

        // A Yixlid Jailer that left in this batch had stripped the graveyards' abilities until then.
        // [indexBefore] is the index as it stood: it answers for events that came before the Jailer
        // left, and for triggers that look back at permanents leaving (CR 603.10a), itself included.
        val removalLeftAt = events.indexOfLast { (it as? ZoneChangeEvent)?.removedGraveyardAbilitiesAt != null }
        val graveyardAbilitiesLostBefore = listOfNotNull(
            state.projectedState.graveyardAbilitiesLostAt,
            battlefieldDepartures.values.mapNotNull { it.removedGraveyardAbilitiesAt }.maxOrNull(),
        ).maxOrNull()
        val indexBefore = if (removalLeftAt < 0) index else buildTriggerIndex(state, graveyardAbilitiesLostBefore)

        // A lord that left in this batch was still granting its triggered abilities ("All Slivers
        // have '…'") when the events before its departure happened (it was there just after them,
        // CR 603.10 — the batch is only read after SBAs removed it), and when the permanents leaving
        // with it left (CR 603.10a) — Fungus Sliver killed by the combat damage that also hit
        // another Sliver, Vampiric Sliver dying alongside another Sliver's victim. The index built
        // from the battlefield as it is now can't see it, so those events get one that lends the
        // departed granter's grants back ([departedGrantIndex]).
        val departedGrants = departedTriggerGrants(state, events)
        val departedGrantIndexes = HashMap<Pair<Boolean, List<Int>>, TriggerIndex>()
        fun departedGrantIndex(base: TriggerIndex, present: List<DepartedTriggerGrants>): TriggerIndex {
            if (present.isEmpty()) return base
            val jailerBefore = base !== index
            return departedGrantIndexes.getOrPut(jailerBefore to present.map { it.eventIndex }) {
                buildTriggerIndex(
                    state,
                    if (jailerBefore) graveyardAbilitiesLostBefore else state.projectedState.graveyardAbilitiesLostAt,
                    present.flatMap { it.grants },
                )
            }
        }
        // The batch-wide look-back detectors below read every granter the batch took away.
        val lookBackIndex = departedGrantIndex(indexBefore, departedGrants)

        val departedObservers = DepartedEntryObservers.of(state, events)

        // CR 603.10b. Reconstruct the pre-phasing battlefield once for the simultaneous
        // status change. Auras that phased out with a permanent still affect its triggers.
        val beforePhasing = if (events.any { it is PhasedOutEvent }) {
            var before = state
            for (change in events.asReversed()) {
                when (change) {
                    is PhasedOutEvent -> before = before.updateEntity(change.entityId) { it.without<PhasedOutComponent>() }
                    is PhasedInEvent -> {
                        val controller = state.projectedState.getController(change.entityId) ?: continue
                        before = before.updateEntity(change.entityId) { it.with(PhasedOutComponent(controller)) }
                    }
                    else -> Unit
                }
            }
            before to buildTriggerIndex(before)
        } else null

        for ((eventIndex, event) in events.withIndex()) {
            // The event as an entrant that is gone was: its last-known information is on it.
            val judged = departedObservers.events[eventIndex]
            // DrawEvent firing counts are derived from CardsDrawnThisTurnComponent, which `state`
            // holds at its POST-batch value. When one execution emits several CardsDrawnEvents for
            // the same player, each event needs to know how many of those draws happened after it
            // so the matcher can reconstruct the count as of that event (firstInDrawStep
            // boundary).
            val samePlayerDrawsLaterInBatch = if (event is CardsDrawnEvent) {
                events.subList(eventIndex + 1, events.size)
                    .filterIsInstance<CardsDrawnEvent>()
                    .filter { it.playerId == event.playerId }
                    .sumOf { it.count }
            } else 0
            if ((event is DamageDealtEvent && !event.continuesInstruction) ||
                (event is CreatureFoughtEvent && !event.continuesInstruction)) damageInstruction++
            val departure = event is ZoneChangeEvent && event.isBattlefieldDeparture
            if (departure) leftSoFar += event.entityId
            val eventIndexed = departedGrantIndex(
                if (event is PermanentsSacrificedEvent || (eventIndex < removalLeftAt && !departure)) indexBefore else index,
                departedGrants.filter { it.presentAt(eventIndex, event) },
            )
            val matching = if (event is PhasedOutEvent && beforePhasing != null) {
                detectTriggersForEvent(beforePhasing.first, event, beforePhasing.second)
            } else {
                detectTriggersForEvent(state, judged, eventIndexed, samePlayerDrawsLaterInBatch, battlefieldDepartures, indexBefore,
                    damageSourceHadLeft = event is DamageDealtEvent && event.sourceId in leftSoFar &&
                        event.sourceId !in state.getBattlefield()) +
                    detectDepartedObservers(state, eventIndex, judged, departedObservers, index)
            }
            val detected = foldSimultaneousEvents(state, matching, event, triggers, foldedSlots, damageInstruction)
            triggers.addAll(detected.mapNotNull { pending ->
                val selfZoneEvent = event is ZoneChangeEvent && event.entityId == pending.sourceId
                val attachedDeparture = selfZoneEvent && pending.ability.binding == TriggerBinding.ATTACHED &&
                    pending.triggerContext.triggeringEntityId != pending.sourceId
                val triggeringZoneEvent = if (event is ZoneChangeEvent && pending.triggerContext.triggeringEntityId == event.entityId) event
                    else if (attachedDeparture) deathAndLeaveDetector.hostDeparture(event, battlefieldDepartures)
                    else null
                val eventContext = (triggeringZoneEvent
                    ?.let {
                        // A damage-death trigger already captured both the dying object and the
                        // damaging host. Rebuilding from the zone event loses the second object.
                        val context = if (it === event && pending.triggerContext.damageSourceId != null)
                            pending.triggerContext else TriggerContext.fromEvent(if (it === event) judged else it)
                        val captured = destructionContext(pending.ability.trigger, it, context)
                        val exploit = if (it.isBattlefieldDeparture) exploits[it.entityId] else null
                        if (exploit == null) captured else captured.copy(exploiterId = exploit.exploiterId)
                    }
                    ?: pending.triggerContext)
                    .let { ctx ->
                        // "When this enters, if it was kicked, …" — freeze the source's own
                        // optional-cost choices at trigger time. The durable cast-choices bag is
                        // stripped when the permanent leaves (CR 400.7), but the intervening "if"
                        // is rechecked on resolution (CR 603.4) and how the spell was cast is
                        // fixed, so removing the permanent in response must not untick it.
                        if (!selfZoneEvent || event.toZone != Zone.BATTLEFIELD) return@let ctx
                        val source = state.getEntity(pending.sourceId) ?: return@let ctx
                        // Same for the mana spent to cast it ("earthbend X, where X is the amount of
                        // mana spent to cast her"): a blink in response returns a new object with
                        // no cast record, and this trigger belongs to the cast one.
                        val paid = ctx.copy(
                            selfCastManaSpent = com.wingedsheep.engine.handlers.ManaSpentReader.snapshot(state, pending.sourceId),
                            selfCastTimeValues = source.get<CastChoicesComponent>()?.castTimeValues?.takeIf { it.isNotEmpty() },
                            // "When this Aura enters attached to a creature, … that creature": the
                            // host it entered on, not whatever it is attached to by resolution.
                            enteredAttachedToEntityId = source.get<AttachedToComponent>()?.targetId
                                ?: (judged as ZoneChangeEvent).lastKnown?.attachedTo,
                        )
                        val definitionId = source.get<CardComponent>()?.cardDefinitionId ?: return@let paid
                        val chosen = source.get<CastChoicesComponent>()?.chosen.orEmpty()
                        val choices = optionalCostChoices(definitionId) { it in chosen }
                        if (choices.isEmpty()) paid else paid.copy(
                            selfCastCostChoices = choices,
                            selfCastAdditionalCostChoices = chosen.filterKeys { it in choices }.mapNotNull { (slot, value) ->
                                (value as? com.wingedsheep.engine.state.components.battlefield.ChoiceValue.NumberChoice)
                                    ?.let { slot to it.amount }
                            }.toMap(),
                        )
                    }
                val sourceEventContext = (event as? ZoneChangeEvent)?.takeIf { selfZoneEvent }?.let(TriggerContext::fromEvent)
                val nextSourceMove = nextMoveAfter(events, eventIndex, pending.sourceId)
                if (!selfZoneEvent && event is ZoneChangeEvent && event.toZone == Zone.BATTLEFIELD &&
                    nextSourceMove?.toZone == Zone.BATTLEFIELD &&
                    (event.simultaneousEntryGroup == null || event.simultaneousEntryGroup != nextSourceMove.simultaneousEntryGroup)) {
                    // A source arriving in a later instruction did not observe this earlier entry.
                    return@mapNotNull null
                }
                // Battlefield entrants observe other entrants in their simultaneous batch even
                // when their own entry was emitted later. Bind that observer's new battlefield
                // object, rather than its old hand/graveyard object. Subsequent departures still
                // use oldObject, preserving the exact visit that observed the event.
                val sourceAtEvent = if (event is ZoneChangeEvent && event.toZone == Zone.BATTLEFIELD &&
                    nextSourceMove?.toZone == Zone.BATTLEFIELD) nextSourceMove.newObject
                else nextSourceMove?.oldObject
                val boundSourceAtEvent = sourceAtEvent ?: state.objectRef(pending.sourceId)
                val enteredViaAnyOfAtom = pending.ability.trigger is com.wingedsheep.sdk.scripting.EventPattern.AnyOf &&
                    event is ZoneChangeEvent && event.toZone == Zone.BATTLEFIELD &&
                    isEntersBattlefieldTrigger(matcher.matchedAtom(
                        pending.ability.trigger, pending.ability.binding, event, pending.sourceId, pending.controllerId, state
                    ))
                pending.copy(enteredViaAnyOfAtom = enteredViaAnyOfAtom, triggerContext = eventContext, objectReferences = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(
                    captured = true,
                    permittedMoves = (com.wingedsheep.engine.handlers.meldArrivalMoves(events, sourceEventContext?.triggeringObject) +
                        com.wingedsheep.engine.handlers.meldArrivalMoves(events, eventContext.triggeringObject) +
                        com.wingedsheep.engine.handlers.discardedIntoExile(event, state)).distinct(),
                    origin = if (selfZoneEvent) sourceEventContext?.triggeringOrigin else boundSourceAtEvent,
                    // CR 400.7f allows the Aura's immediate graveyard object, including the unattached SBA.
                    source = if (attachedDeparture && event.toZone != Zone.GRAVEYARD)
                        sourceEventContext?.triggeringOrigin
                    else if (selfZoneEvent) sourceEventContext?.triggeringObject else boundSourceAtEvent,
                    triggering = if (triggeringZoneEvent != null) eventContext.triggeringObject
                    else eventContext.triggeringObject ?: pending.triggerContext.triggeringEntityId?.let { id ->
                        nextMoveAfter(events, eventIndex, id)?.oldObject ?: state.objectRef(id)
                    },
                    damageSource = pending.triggerContext.damageSourceId?.let { id ->
                        nextMoveAfter(events, eventIndex, id)?.oldObject ?: state.objectRef(id)
                    },
                ))
            })
        }

        // "Whenever a -1/-1 counter is put on a creature" triggers once per counter, not per
        // recipient (Flourishing Defenses' ruling), so fan its triggers out.
        expandPerCounterTriggers(triggers)

        // Rule 603.10a: "Look back in time" for permanents leaving the battlefield together.
        // When several permanents leave at the same time (e.g., Infest, or a mass exile),
        // each one's leaves-the-battlefield triggers should still see the others leaving.
        // The main loop in detectTriggersForEvent only checks battlefield permanents,
        // so departed ones miss each other's departures. Fix that here.
        deathAndLeaveDetector.detectSimultaneousDepartureTriggers(state, index.statics, events, triggers)
        // The same look-back for "a creature dealt damage by this creature this turn dies" whose
        // damaging creature died alongside its victim (Dread Slaver trading in combat).
        deathAndLeaveDetector.detectDepartedDamagingSourceDiesTriggers(state, index.statics, events, triggers)
        // "Whenever counters are removed from this" on a permanent the same batch then took off the
        // battlefield (Chandra, Fire Artisan dying to combat damage).
        deathAndLeaveDetector.detectDepartedCounterRemovalTriggers(state, index.statics, events, triggers)

        // Detect "whenever one or more cards are put into your graveyard from your library"
        // batching triggers (e.g., Sidisi, Brood Tyrant). Groups library→graveyard zone changes
        // and fires the trigger at most once per controller.
        detectLibraryToGraveyardBatchTriggers(state, events, triggers, index)

        // Detect "whenever one or more [filtered] cards are put into your graveyard from anywhere"
        // batching triggers (e.g., Moonshadow). Groups all to-graveyard zone changes by owner
        // and fires the trigger at most once per controller.
        detectAnyToGraveyardBatchTriggers(state, events, triggers, index)

        // Detect "whenever one or more cards leave your graveyard" batching triggers
        // (e.g., Attuned Hunter, Kishla Skimmer). Groups from-graveyard zone changes by the
        // owner of that graveyard and fires the trigger at most once per controller. The
        // "during your turn" restriction is a triggerRestriction (Conditions.IsYourTurn) on the card.
        detectCardsLeftGraveyardBatchTriggers(state, events, triggers, index)

        // Detect "whenever one or more cards are put into exile from graveyards and/or the
        // battlefield" batching triggers (Ketramose, the New Dawn). Unlike the graveyard batches
        // this is not scoped to one player's zones, so it fires once per qualifying source.
        detectCardsPutIntoExileBatchTriggers(state, events, triggers, index)

        // Detect "whenever you sacrifice one or more [permanents]" batching triggers
        // (e.g., Camellia, the Seedmiser). Groups sacrifice events per controller
        // and fires the trigger at most once per controller.
        detectSacrificeBatchTriggers(state, events, triggers, lookBackIndex)

        // Detect "whenever one or more [filtered] permanents become tapped" batching triggers
        // (e.g., Deeproot Pilgrimage). Fires the trigger at most once per source regardless of how
        // many matching permanents were tapped simultaneously; the per-event path skips batch taps.
        detectTapBatchTriggers(state, events, triggers, index)

        // Detect "whenever you and/or one or more permanents you control become the target of a
        // spell or ability …" batching triggers (BecomesTargetEvent(batch = true), e.g. Leyline of
        // Combustion). Fires once per targeting spell or ability; the per-event path skips them.
        detectBecomesTargetBatchTriggers(state, events, triggers, index)

        // Detect "whenever one or more [players] lose [exactly N] life" batching triggers
        // (LifeLossEvent(batch = true), e.g. Ob Nixilis, Captive Kingpin). Fires once per life-loss
        // occurrence (simultaneous damage summed per player); the per-event path skips them.
        detectLifeLossBatchTriggers(state, events, triggers, index)

        // Detect "whenever you untap one or more permanents …" batching triggers (e.g. The
        // Millennium Calendar). The untap step untaps all your permanents in one batch; this fires
        // the trigger once for that batch and exposes the untapped permanents so a "that many"
        // payoff can count them. The per-event path skips batch untaps.
        detectUntapBatchTriggers(state, events, triggers, index)

        // Detect "whenever you put one or more counters on one or more [permanents]" batching
        // triggers (CountersPlacedEvent(batch = true), e.g. Invisible Woman, Sue Storm). One effect
        // that puts counters on several permanents emits one CountersAddedEvent per recipient; this
        // fires the trigger once for that batch, not once per recipient. The per-event path skips
        // batch counter placements.
        detectCountersPlacedBatchTriggers(state, events, triggers, index)

        // Detect "whenever one or more [creatures] you control deal combat damage to a player"
        // batching triggers (e.g., Kastral, the Windcrested). Groups combat damage events
        // and fires the trigger at most once per observer.
        detectCombatDamageBatchTriggers(state, events, triggers, state.projectedState, lookBackIndex)

        // Detect recipient-side "whenever one or more [creatures] are dealt [excess] damage"
        // batching triggers (DealsDamageEvent(batch = true), e.g. Magmatic Galleon). Fires the
        // trigger at most once per observer regardless of how many recipients were damaged
        // simultaneously; the per-event observer path skips batch triggers.
        damageDetector.detectDamageObserverBatchTriggers(state, events, triggers, lookBackIndex)

        // Detect "whenever one or more creatures you control leave the battlefield without dying"
        // batching triggers (e.g., Dour Port-Mage). Nefarious Imp also observes deaths.
        detectLeaveBattlefieldWithoutDyingBatchTriggers(state, events, triggers, lookBackIndex)

        // Detect "whenever one or more [other] creatures you control die" batching triggers
        // (e.g., Vengeful Townsfolk). Groups battlefield→graveyard zone changes by each dying
        // creature's last-known controller and fires the trigger at most once per controller —
        // so a board wipe that kills several of a player's creatures fires the trigger once,
        // not once per creature (the over-counting a per-creature death trigger would suffer).
        detectCreaturesDiedBatchTriggers(state, events, triggers, lookBackIndex)

        // Detect "whenever one or more [filtered] permanents you control enter the battlefield"
        // batching triggers (e.g., Builder's Talent). Groups zone changes to battlefield
        // and fires the trigger at most once per observer.
        detectPermanentsEnteredBatchTriggers(state, departedObservers, triggers, index)

        // A `ReflexiveTriggerEffect`'s action half completed — turn it into a real CR 603.12
        // reflexive triggered ability instead of resolving it inline. Unconditional: the event
        // itself IS the trigger condition, so this bypasses TriggerIndex/TriggerSpec matching
        // entirely and constructs one PendingTrigger per event directly.
        detectReflexiveTriggers(events, triggers)

        // Detect "When you unlock this door" triggers (CR 709.5h, DSK Rooms).
        // Face-aware: only the unlocked face's "When you unlock this door" abilities fire.
        detectDoorUnlockedTriggers(state, events, triggers)

        // Detect "When this Class becomes level N" triggers.
        // Class level-up events fire ETB triggers from the newly gained class level.
        detectClassLevelUpTriggers(state, events, triggers)

        // Detect Saga chapter triggers from lore counter additions
        detectSagaChapterTriggers(state, events, triggers)

        // Room abilities (CR 309.4c): "When you move your venture marker into this room, …".
        DungeonRoomAbilities.detect(events, triggers)

        if (state.variants != null) {
            com.wingedsheep.engine.mechanics.variants.VariantDeckService.detectDetached(events, triggers, cardRegistry)
        }

        // The initiative's inherent triggers that fire off events (CR 726.2) — the venture on
        // taking it, and the batched combat-damage steal.
        InitiativeAbilities.detectTakeVentures(events, triggers)
        InitiativeAbilities.detectCombatDamageSteals(state, events, triggers)

        // Duplicate triggers for "additional time" static abilities (e.g., Naban, Panharmonicon,
        // Gandalf the White). When a permanent matching the filter enters or leaves the
        // battlefield (per the static's directions), triggered abilities on the controller's
        // permanents that fired from that event trigger an additional time per copy.
        duplicateETBOrLTBTriggers(state, departedObservers, triggers)

        // Duplicate triggers caused by a creature being declared as an attacker (Windcrag Siege's
        // Mardu mode). The attack-cause analogue of duplicateETBTriggers.
        duplicateAttackTriggers(state, events, triggers)

        // Duplicate spell-cast / spell-copied triggers caused by a matching spell (Veyran, Voice of
        // Duality). The cast-cause analogue of duplicateAttackTriggers.
        duplicateCastOrCopyTriggers(state, events, triggers)

        // Duplicate triggers caused by matching damage (Felix Five-Boots; Wayta, Trainer Prodigy).
        duplicateDamageTriggers(state, events, triggers)

        // Duplicate life-gain triggers caused by the doubler's controller gaining life (Dr. Beverly
        // Crusher). The life-gain-cause analogue of duplicateCastOrCopyTriggers.
        duplicateLifeGainTriggers(state, events, triggers)

        // Duplicate death/leave-the-battlefield triggers caused by a creature dying (Teysa Karlov;
        // The Masamune's granted ability). The death-cause analogue of duplicateAttackTriggers.
        duplicateDeathTriggers(state, events, triggers)

        // Duplicate triggers for "all triggers from a filtered source trigger again" static
        // abilities (e.g., Twinflame Travelers). For each pending trigger whose source matches
        // a doubler's filter, add a copy.
        duplicateSourceTriggers(state, triggers, departedObservers)

        // Duplicate dungeon room abilities for their owner's AdditionalDungeonRoomTriggers statics
        // (Hama Pashar, Ruin Seeker). Room abilities trigger from the command zone, outside any
        // permanent filter's reach, so they get their own pass.
        duplicateDungeonRoomTriggers(state, triggers)

        // Detect event-based delayed triggers (e.g. Long River Lurker's
        // "whenever that creature deals combat damage this turn, you may exile it").
        detectEventBasedDelayedTriggers(state, events, triggers)

        // Detect evoke sacrifice triggers: when a permanent enters with EvokedComponent,
        // create a "sacrifice self" delayed trigger (CR 702.74)
        detectEvokeSacrificeTriggers(state, events, triggers)

        // Detect Decayed's attack trigger (CR 702.147a): when a creature with Decayed is declared
        // as an attacker, it must be sacrificed at end of combat.
        detectDecayedAttackTriggers(state, events, triggers)

        // Torpor Orb / Hushbringer family (SuppressZoneChangeTriggers): remove every pending
        // trigger that a matching permanent entering the battlefield or dying caused. Runs after
        // all ETB and death detection paths so it covers the per-permanent and batch paths and
        // duplicated (Panharmonicon) copies uniformly.
        suppressZoneChangeTriggers(state, departedObservers, triggers)

        // Rule 603.4: an ability whose intervening-if is false doesn't trigger at all, so drop
        // those first — a failing instance must not take a simultaneous instance's once-per-turn
        // slot. Then cap once-per-turn triggers and dedupe simultaneous fires
        // (see [capOncePerTurnTriggers]).
        val conditionMet = matcher.filterByTriggerCondition(state, assignGranterIds(state, triggers, events))
        return matcher.sortByApnapOrder(state, capOncePerTurnTriggers(state, conditionMet))
    }

    /**
     * Stamp each granted triggered ability with the permanent that granted it (an Equipment/Aura
     * granting a trigger to the attached creature), so the resolving effect can reference its
     * granter (CR 201.5a) via [com.wingedsheep.engine.handlers.EffectContext.granterId] — e.g. Dire
     * Blunderbuss's "sacrifice an artifact other than Dire Blunderbuss". Applied uniformly to every
     * event-based path (per-event scan plus the batch/duplicate detectors that append directly to
     * the trigger list) and to [detectPhaseStepTriggers], so a granted upkeep/step trigger is
     * covered too — not just the attack-trigger case.
     *
     * When several identical granters are attached to the same creature (two copies of the same
     * Equipment), each fires its own trigger with an identical `abilityId`; a per-`(source, ability)`
     * cursor hands the granting attachments out in index order so the N triggers map 1:1 onto the N
     * granters instead of all collapsing onto the first. Triggers beyond the granter count (e.g. a
     * Panharmonicon-doubled copy) clamp to the last granter, keeping the doubled copy pointed at the
     * same Equipment. Cheap: [TriggerAbilityResolver.resolveGranterIds] is O(1) for the un-attached
     * majority.
     */
    private fun assignGranterIds(
        state: GameState,
        triggers: List<PendingTrigger>,
        events: List<EngineGameEvent> = emptyList(),
    ): List<PendingTrigger> {
        val cursor = HashMap<Pair<EntityId, com.wingedsheep.sdk.scripting.AbilityId>, Int>()
        return triggers.map { unstamped ->
            var trigger = unstamped.copy(sourceBattlefieldTimestamp = unstamped.sourceBattlefieldTimestamp
                ?: unstamped.triggerContext.triggeringBattlefieldTimestamp
                    ?.takeIf { unstamped.triggerContext.triggeringEntityId == unstamped.sourceId }
                ?: state.getEntity(unstamped.sourceId)
                    ?.get<com.wingedsheep.engine.state.components.battlefield.BattlefieldEntryTimestampComponent>()?.timestamp)
            if (!trigger.objectReferences.captured) {
                val triggerContext = trigger.triggerContext
                val selfEvent = triggerContext.triggeringEntityId == trigger.sourceId
                val departure = events.filterIsInstance<ZoneChangeEvent>().firstOrNull {
                    it.entityId == trigger.sourceId && it.isBattlefieldDeparture &&
                        (trigger.sourceBattlefieldTimestamp == null ||
                            it.lastKnown?.battlefieldEntryTimestamp == trigger.sourceBattlefieldTimestamp)
                }
                val origin = if (selfEvent && triggerContext.triggeringOrigin != null) triggerContext.triggeringOrigin
                    else departure?.oldObject ?: state.objectRef(trigger.sourceId)
                val actionable = if (selfEvent && triggerContext.triggeringObject != null) triggerContext.triggeringObject else origin
                trigger = trigger.copy(objectReferences = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(
                    captured = true, origin = origin, source = actionable,
                    permittedMoves = (com.wingedsheep.engine.handlers.meldArrivalMoves(events, actionable) +
                        com.wingedsheep.engine.handlers.meldArrivalMoves(events, triggerContext.triggeringObject)).distinct(),
                    triggering = triggerContext.triggeringObject ?: triggerContext.triggeringEntityId?.let { id ->
                        events.filterIsInstance<ZoneChangeEvent>().lastOrNull { it.entityId == id }?.newObject
                            ?: state.objectRef(id)
                    },
                    damageSource = triggerContext.damageSourceId?.let { id ->
                        events.filterIsInstance<ZoneChangeEvent>().firstOrNull { it.entityId == id }?.oldObject
                            ?: state.objectRef(id)
                    },
                ))
            }
            val granters = abilityResolver.resolveGranterIds(state, trigger.sourceId, trigger.ability.id)
            if (granters.isEmpty()) return@map trigger
            val key = trigger.sourceId to trigger.ability.id
            val i = cursor.getOrDefault(key, 0)
            cursor[key] = i + 1
            val granterId = granters.getOrElse(i) { granters.last() }
            trigger.copy(
                granterId = granterId,
                // A granter that left in this very event is captured as the object that left (CR 400.7).
                objectReferences = trigger.objectReferences.copy(
                    granter = events.filterIsInstance<ZoneChangeEvent>()
                        .firstOrNull { it.entityId == granterId && it.isBattlefieldDeparture }?.oldObject
                        ?: state.objectRef(granterId),
                ),
            )
        }
    }

    /**
     * Filter [triggers] for the per-turn trigger caps — "this ability triggers only once each turn"
     * (`oncePerTurn`) and "…only N times each turn" (`triggersPerTurn`, Nadu) — and the lifetime
     * "triggers only once" cap (`triggersOnce`).
     *
     * Two cuts, in order:
     *  1. Drop any capped trigger whose source has already used up that ability id's allowance
     *     (tracked by [TriggeredAbilityFiredThisTurnComponent], stamped when the trigger is put on
     *     the stack — `TriggerProcessor.processSingleTrigger` — not when it resolves).
     *  2. Within this single detection pass, keep only as many triggers per `(sourceId, abilityId)`
     *     as the allowance has left. The fired-this-turn tracker is only written once a detected
     *     trigger reaches the processor, so a single multi-subject event (e.g. a player discarding
     *     two cards, which fires a per-card "whenever a player discards" trigger twice) would
     *     otherwise queue every instance from one pass before any is processed and stamps the
     *     tracker. This dedupe enforces the cap for batch-style triggers — e.g. Hostile
     *     Investigator investigating once even when several cards are discarded at once, and a
     *     creature with Nadu's ability targeted by three objects at once triggering only twice.
     *
     * Uncapped triggers are never deduped (two lord bonuses, two prowess fires, etc. must all
     * survive).
     */
    private fun capOncePerTurnTriggers(
        state: GameState,
        triggers: List<PendingTrigger>
    ): List<PendingTrigger> {
        val queued = HashMap<Pair<EntityId, com.wingedsheep.sdk.scripting.AbilityId>, Int>()
        return triggers.filter { trigger ->
            val ability = trigger.ability
            val perTurnCap = ability.perTurnTriggerCap
            if (perTurnCap == null && !ability.triggersOnce) return@filter true
            val entity = state.getEntity(trigger.sourceId)
            // The allowance left this turn (per-turn caps) or ever (lifetime cap) before this pass.
            var allowance = perTurnCap?.let { cap ->
                cap - (entity?.get<TriggeredAbilityFiredThisTurnComponent>()?.timesFired(ability.id) ?: 0)
            } ?: 1
            if (ability.triggersOnce) {
                val everTracker = entity?.get<TriggeredAbilityFiredEverComponent>()
                if (everTracker != null && everTracker.hasFired(ability.id)) return@filter false
                allowance = minOf(allowance, 1)
            }
            // Collapse simultaneous fires of the same ability from the same source down to it.
            val key = trigger.sourceId to ability.id
            val already = queued.getOrDefault(key, 0)
            if (already >= allowance) return@filter false
            queued[key] = already + 1
            true
        }
    }

    /**
     * Detect delayed triggers that should fire at the given step.
     * Returns the pending triggers and the IDs of consumed delayed triggers.
     */
    fun detectDelayedTriggers(state: GameState, step: Step): Pair<List<PendingTrigger>, Set<String>> {
        val matching = state.delayedTriggers.filter { delayed ->
            delayed.trigger == null && !delayed.sourceWindowEnded(state) &&
                delayed.fireAtStep?.let { delayed.stepScope.matches(it, step) } == true &&
                // "your next end step" is the team's in a shared team turn (CR 805.4) — the
                // non-representative head is never `activePlayerId`, so equality would strand
                // every one of their step-keyed delayed triggers.
                (delayed.fireOnPlayerId == null || state.isActiveTurnFor(delayed.fireOnPlayerId)) &&
                (delayed.notBeforeTurn == null || state.turnNumber >= delayed.notBeforeTurn)
        }
        if (matching.isEmpty()) return emptyList<PendingTrigger>() to emptySet()

        val triggers = matching.mapNotNull { delayed ->
            val carried = delayed.carriedPipelineFor(state)
            val pending = PendingTrigger(
                ability = TriggeredAbility.create(
                    id = AbilityId("delayed_${delayed.id}"),
                    trigger = EventPattern.StepEvent(Step.END, Player.Each),
                    binding = TriggerBinding.ANY,
                    effect = delayed.effect,
                    targetRequirement = delayed.targetRequirement,
                    additionalTargetRequirements = delayed.additionalTargetRequirements,
                    interveningIf = delayed.interveningIf
                ),
                sourceId = delayed.sourceId,
                objectReferences = delayed.objectReferences.copy(captured = true),
                sourceName = delayed.sourceName,
                controllerId = delayed.controllerId,
                triggerContext = TriggerContext(
                    step = step,
                    // A step-based trigger has no event to name a triggering entity, so the one it
                    // was told to watch stands in — "destroy all creatures that blocked or were
                    // blocked by *it* this turn" (Gaze of the Gorgon) reads the watched creature
                    // through EffectTarget.TriggeringEntity.
                    triggeringEntityId = delayed.fireOnPlayerId ?: delayed.watchedEntityId,
                    triggeringPlayerId = delayed.fireOnPlayerId,
                    capturedEntitySnapshots = delayed.capturedEntitySnapshots.ifEmpty { null }
                ),
                carriedPipeline = carried
            )
            // CR 603.4's first check. A false clause still uses up "the next" step.
            pending.takeIf {
                delayed.interveningIf == null || conditionEvaluator.evaluate(
                    state, delayed.interveningIf, EffectContext(
                        sourceId = pending.sourceId,
                        controllerId = pending.controllerId,
                        objectReferences = pending.objectReferences,
                        triggerContext = pending.triggerContext,
                        triggeringEntityId = pending.triggerContext.triggeringEntityId,
                        triggeringPlayerId = pending.triggerContext.triggeringPlayerId,
                        pipeline = carried ?: com.wingedsheep.engine.handlers.PipelineState.EMPTY,
                    )
                )
            }
        }
        val consumedIds = matching.filterNot { it.repeatAtEachMatchingStep }.map { it.id }.toSet()
        return matcher.sortByApnapOrder(state, triggers) to consumedIds
    }

    /**
     * CR 805.4d: a shared "each upkeep" happens once. An ability that refers to "that player"
     * at the beginning of each player's or opponent's step triggers once per active teammate.
     * Bind before checking intervening-if clauses, keeping the ability's controller unchanged.
     */
    private fun bindSharedStepPlayers(state: GameState, activePlayerId: EntityId, triggers: MutableList<PendingTrigger>) {
        if (!state.format.sharesTeamTurns) return
        val team = state.sharedTurnTeam(activePlayerId)
        if (team.size < 2) return
        // Visit only the original batch. Attached abilities and radiation already bind a player.
        for (index in triggers.indices) {
            val pending = triggers[index]
            if (pending.triggerContext.triggeringPlayerId != null) continue
            val event = pending.ability.trigger as? EventPattern.StepEvent ?: continue
            if (event.player != Player.Each && event.player != Player.EachOpponent) continue
            if (!pending.ability.refersToStepPlayer()) continue
            for (player in team) {
                val bound = pending.copy(triggerContext = pending.triggerContext.copy(
                    triggeringEntityId = player, triggeringPlayerId = player
                ))
                if (player == activePlayerId) triggers[index] = bound else triggers.add(bound)
            }
        }
    }

    private fun TriggeredAbility.refersToStepPlayer(): Boolean {
        var found = false
        ScriptTreeWalker.forEachNode(TriggeredAbility.serializer(), this) { node ->
            if (node == Player.TriggeringPlayer || node == Chooser.TriggeringPlayer ||
                node == TargetChooser.TriggeringPlayer || node == ControllerPredicate.ControlledByTriggeringPlayer ||
                node == ControllerPredicate.OwnedByTriggeringPlayer
            ) found = true
        }
        return found
    }

    /**
     * Detect triggers for phase/step changes.
     * Uses trigger index to only check entities with step-based triggers.
     */
    fun detectPhaseStepTriggers(
        state: GameState,
        step: Step,
        activePlayerId: EntityId,
        prebuiltIndex: TriggerIndex? = null,
    ): List<PendingTrigger> {
        val index = prebuiltIndex ?: buildTriggerIndex(state)
        val triggers = mutableListOf<PendingTrigger>()
        val projected = state.projectedState

        // Check battlefield entities with StepEvent triggers
        for (entry in index.getEntitiesForCategory(TriggerCategory.STEP)) {
            for (ability in entry.abilities) {
                if (Zone.BATTLEFIELD !in ability.activeZones) continue
                // ATTACHED step triggers are timed by the enchanted permanent's controller and are
                // detected through `aurasByTarget` below. Another step trigger on the same entity
                // (Takklemaggot's granted "that player's upkeep") files it under STEP too, which
                // must not fire the ATTACHED one on its own controller's step.
                if (ability.binding == TriggerBinding.ATTACHED) continue
                if (matcher.matchesStepTrigger(ability.trigger, step, entry.controllerId, state, entry.entityId)) {
                    triggers.add(
                        PendingTrigger(
                            ability = ability,
                            sourceId = entry.entityId,
                            sourceName = entry.cardComponent.name,
                            controllerId = entry.controllerId,
                            triggerContext = TriggerContext(step = step, triggeringEntityId = activePlayerId)
                        )
                    )
                }
            }
        }

        // Check ATTACHED step triggers on auras — "at the beginning of the upkeep of enchanted
        // creature's controller" (Lingering Death, Wanderlust). The binding re-scopes only the
        // *timing*: StepEvent(Player.You) reads the attached permanent's controller. The trigger is
        // still the Aura's, so the Aura's controller controls it (CR 113.8) and it is put on the
        // stack in that player's APNAP slot (CR 603.3b). "That player" — the attached permanent's
        // controller — is bound as the triggering player, for `Player.TriggeringPlayer` to read.
        // An ability the Aura *grants* the creature ("enchanted creature has 'at the beginning of
        // your upkeep …'") is a GrantTriggeredAbility instead (Custody Battle), owned by the creature.
        for ((targetId, attachments) in index.aurasByTarget) {
            val enchantedController = projected.getController(targetId) ?: continue
            for (entry in attachments) {
                for (ability in entry.abilities) {
                    if (ability.binding != TriggerBinding.ATTACHED) continue
                    if (Zone.BATTLEFIELD !in ability.activeZones) continue
                    if (matcher.matchesStepTrigger(ability.trigger, step, enchantedController, state)) {
                        triggers.add(
                            PendingTrigger(
                                ability = ability,
                                sourceId = entry.entityId,
                                sourceName = entry.cardComponent.name,
                                controllerId = entry.controllerId,
                                triggerContext = TriggerContext(
                                    step = step,
                                    // The permanent it was attached to as it triggered: moving the Aura
                                    // in response doesn't change which one "that creature" is.
                                    triggeringEntityId = targetId,
                                    triggeringPlayerId = enchantedController
                                )
                            )
                        )
                    }
                }
            }
        }

        // Check the non-battlefield zones a card's abilities can function from for step-based
        // triggers (CR 113.6b). Graveyard: Gigapede's upkeep return. Exile: suspend's countdown,
        // paradigm's main-phase offer. Command zone: an *eminence* ability worded as a step trigger
        // (Arahbo, Roar of the World's beginning-of-combat pump).
        //
        // Cards in all three are owned rather than controlled, so the owner is the controller of
        // any ability they produce.
        for (entry in index.outsideBattlefield) {
            for (ability in entry.abilities) {
                if (matcher.matchesStepTrigger(ability.trigger, step, entry.controllerId, state, entry.entityId)) {
                    triggers.add(
                        PendingTrigger(
                            ability = ability,
                            sourceId = entry.entityId,
                            sourceName = entry.cardComponent.name,
                            controllerId = entry.controllerId,
                            triggerContext = TriggerContext(step = step, triggeringEntityId = activePlayerId)
                        )
                    )
                }
            }
        }

        // Check global granted triggered abilities for step-based triggers
        // (e.g., Dimensional Breach creates a permanent global upkeep trigger)
        for (global in state.globalGrantedTriggeredAbilities) {
            val ability = global.ability
            if (matcher.matchesStepTrigger(ability.trigger, step, global.controllerId, state, global.sourceId)) {
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = global.sourceId,
                        sourceName = global.sourceName,
                        controllerId = global.controllerId,
                        triggerContext = TriggerContext(step = step, triggeringEntityId = activePlayerId)
                    )
                )
            }
        }

        // Radiation has no source and is controlled by each active player (CR 728.1).
        if (step == com.wingedsheep.sdk.core.Step.PRECOMBAT_MAIN) {
            for (player in state.sharedTurnTeam(activePlayerId)) {
                val ability = RadiationAbilities.ability
                triggers.add(PendingTrigger(
                    ability = ability,
                    sourceId = player,
                    sourceName = RadiationAbilities.SOURCE_NAME,
                    controllerId = player,
                    triggerContext = TriggerContext(step = step, triggeringEntityId = player, triggeringPlayerId = player)
                ))
            }
        }

        // The monarch's inherent end-step draw (CR 725.2) — sourceless, controlled by the monarch.
        state.monarch?.let { monarch ->
            val ability = MonarchAbilities.endStepDraw
            if (matcher.matchesStepTrigger(ability.trigger, step, monarch, state, monarch)) {
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = monarch,
                        sourceName = MonarchService.SOURCE_NAME,
                        controllerId = monarch,
                        triggerContext = TriggerContext(step = step, triggeringEntityId = activePlayerId)
                    )
                )
            }
        }

        // The initiative's inherent upkeep venture (CR 726.2) — sourceless, controlled by the holder.
        state.initiative?.let { holder ->
            val ability = InitiativeAbilities.upkeepVenture
            if (matcher.matchesStepTrigger(ability.trigger, step, holder, state, holder)) {
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = holder,
                        sourceName = com.wingedsheep.engine.mechanics.initiative.InitiativeService.SOURCE_NAME,
                        controllerId = holder,
                        triggerContext = TriggerContext(step = step, triggeringEntityId = activePlayerId)
                    )
                )
            }
        }

        bindSharedStepPlayers(state, activePlayerId, triggers)

        // Duplicate triggers for "all triggers from a filtered source trigger again" static
        // abilities (e.g., Twinflame Travelers) — also applies to phase/step triggers.
        duplicateSourceTriggers(state, triggers)

        // Rule 603.4: an ability whose intervening-if is false doesn't trigger at all, so drop
        // those first — a failing instance must not take a simultaneous instance's once-per-turn
        // slot. Then cap once-per-turn triggers and dedupe simultaneous fires
        // (see [capOncePerTurnTriggers]).
        val conditionMet = matcher.filterByTriggerCondition(state, assignGranterIds(state, triggers))
        return matcher.sortByApnapOrder(state, capOncePerTurnTriggers(state, conditionMet))
    }

    /**
     * Detect event-based delayed triggered abilities scoped to a watched entity.
     *
     * Unlike step-based delayed triggers, event-based ones are NOT consumed on fire —
     * they may fire multiple times before expiry (e.g., double strike combat damage).
     * They are removed only by their [DelayedTriggerExpiry] (e.g., end of turn cleanup).
     */
    /**
     * When a permanent enters the battlefield with EvokedComponent, create a "sacrifice self"
     * trigger that goes on the stack as a separate triggered ability (CR 702.74).
     * The ETB triggers and the sacrifice trigger are siblings on the stack — the player
     * can respond between them.
     */
    private fun detectEvokeSacrificeTriggers(
        state: GameState,
        events: List<EngineGameEvent>,
        triggers: MutableList<PendingTrigger>
    ) {
        val etbEvents = events.filterIsInstance<ZoneChangeEvent>().filter { it.toZone == Zone.BATTLEFIELD }
        for (event in etbEvents) {
            val entity = state.getEntity(event.entityId) ?: continue
            if (!entity.has<com.wingedsheep.engine.state.components.battlefield.EvokedComponent>()) continue
            val cardComponent = entity.get<CardComponent>() ?: continue
            val controllerId = state.controllerOf(event.entityId) ?: event.ownerId

            // Create a sacrifice-self trigger
            val sacrificeAbility = TriggeredAbility.create(
                id = AbilityId("evoke_sacrifice"),
                trigger = com.wingedsheep.sdk.scripting.EventPattern.ZoneChangeEvent(to = Zone.BATTLEFIELD),
                binding = TriggerBinding.SELF,
                effect = com.wingedsheep.sdk.dsl.Effects.SacrificeTarget(
                    com.wingedsheep.sdk.scripting.targets.EffectTarget.Self
                ),
                // The name is interpolated into the text, so the mask has to be applied here —
                // masking AbilityTriggeredEvent.sourceName downstream would leave it in the
                // description. Evoke can't apply to a face-down cast today; Decayed below can.
                descriptionOverride =
                    "Evoke — Sacrifice ${nameVisibleToAll(state, event.entityId, cardComponent.name)}"
            )
            triggers.add(
                PendingTrigger(
                    ability = sacrificeAbility,
                    sourceId = event.entityId,
                    sourceName = cardComponent.name,
                    controllerId = controllerId,
                    triggerContext = TriggerContext(triggeringEntityId = event.entityId)
                )
            )
        }
    }

    /**
     * CR 702.147a — Decayed's triggered half, driven by the projected [Keyword.DECAYED] whatever
     * granted it: a printed `card { decayed() }`, a token created "with decayed"
     * (`CreateTokenEffect.keywords`), a decayed counter, or a gained-keyword effect. When such a
     * creature is declared as an attacker, fire an attack-triggered ability that schedules a
     * "sacrifice it at end of combat" delayed trigger (via [CreateDelayedTriggerEffect], step
     * [Step.END_COMBAT]). The "can't block" static half is handled in projection ([StateProjector]).
     */
    private fun detectDecayedAttackTriggers(
        state: GameState,
        events: List<EngineGameEvent>,
        triggers: MutableList<PendingTrigger>
    ) {
        val declaredAttackers = events.filterIsInstance<AttackersDeclaredEvent>()
            .flatMap { it.attackers }
            .distinct()
        for (attackerId in declaredAttackers) {
            if (!state.projectedState.hasKeyword(attackerId, Keyword.DECAYED)) continue
            val entity = state.getEntity(attackerId) ?: continue
            val cardComponent = entity.get<CardComponent>() ?: continue
            val controllerId = state.controllerOf(attackerId) ?: continue

            val sacrificeAtEndOfCombat = TriggeredAbility.create(
                id = AbilityId("decayed_sacrifice"),
                trigger = com.wingedsheep.sdk.scripting.EventPattern.AttackEvent(),
                binding = TriggerBinding.SELF,
                effect = com.wingedsheep.sdk.scripting.effects.CreateDelayedTriggerEffect(
                    step = Step.END_COMBAT,
                    effect = com.wingedsheep.sdk.dsl.Effects.SacrificeTarget(
                        com.wingedsheep.sdk.scripting.targets.EffectTarget.Self
                    )
                ),
                descriptionOverride = "Decayed — When " +
                    "${nameVisibleToAll(state, attackerId, cardComponent.name)} attacks, " +
                    "sacrifice it at end of combat."
            )
            triggers.add(
                PendingTrigger(
                    ability = sacrificeAtEndOfCombat,
                    sourceId = attackerId,
                    sourceName = cardComponent.name,
                    controllerId = controllerId,
                    triggerContext = TriggerContext(triggeringEntityId = attackerId)
                )
            )
        }
    }

    /**
     * Torpor Orb / Hushbringer family ([SuppressZoneChangeTriggers]): strip every pending trigger
     * that a *matching permanent entering the battlefield* or *dying* caused, per each lock's
     * [SuppressZoneChangeTriggers.causes].
     *
     * **Entering.** Per Torpor Orb's Gatherer rulings this suppresses both the entering permanent's
     * own enters-the-battlefield triggers and any other permanent's "whenever a [...] enters"
     * trigger whose triggering object is that permanent — the gate is whether the entering object
     * matches [SuppressZoneChangeTriggers.filter] in projected state (continuous effects apply), not
     * what the watching trigger's text names. Locks on the battlefield now count, and those that
     * left it only after the entry ([DepartedEntryObservers]).
     *
     * **Dying.** Per Hushbringer's rulings: every dies / put-into-a-graveyard-from-the-battlefield /
     * leaves-the-battlefield trigger the death caused, per-object and batched alike, with the dying
     * object matched by its last-known information. Those abilities look back in time, so a lock
     * that left the battlefield in this same batch (Hushbringer dying alongside the others, or itself)
     * still counts. A "put into a graveyard from anywhere" trigger does not look back: only a lock
     * still on the battlefield stops it, and never for the dying card's own ability.
     *
     * Replacement effects (enters with counters/tapped, exile instead of dying) and "as it enters"
     * choices are untouched because they never become [PendingTrigger]s. A lock that has lost all
     * abilities (Infinite Coursework on Karn, Argent Defender) is inert: the lock is the permanent's
     * own ability.
     *
     * Operates as a final filter over the already-detected batch, so it covers the per-permanent
     * paths ([detectTriggersForEvent], the simultaneous-departure look-back), the batch paths
     * ([detectPermanentsEnteredBatchTriggers], [detectCreaturesDiedBatchTriggers],
     * [detectAnyToGraveyardBatchTriggers]), and Panharmonicon-style duplicates uniformly.
     */
    private fun suppressZoneChangeTriggers(
        state: GameState,
        departedObservers: DepartedEntryObservers,
        triggers: MutableList<PendingTrigger>
    ) {
        if (triggers.isEmpty()) return

        val events = departedObservers.events
        val zoneChanges = events.filterIsInstance<ZoneChangeEvent>()
        // Which permanents entered the battlefield, and which died, in this batch.
        val entries = events.withIndex().filter { (_, event) -> event is ZoneChangeEvent && event.toZone == Zone.BATTLEFIELD }
            .groupBy({ (it.value as ZoneChangeEvent).entityId }, { it.index to it.value as ZoneChangeEvent })
        val enteredIds = entries.keys
        val deaths = zoneChanges.asSequence()
            .filter { it.isBattlefieldDeparture && it.toZone == Zone.GRAVEYARD && it.lastKnown != null }
            .associateBy { it.entityId }
        if (enteredIds.isEmpty() && deaths.isEmpty()) return

        // Active locks: on the battlefield now, plus — for the look-back dying case — any that left
        // the battlefield in this batch, read off their departure snapshot. The lock's controller
        // is the reference player for the filter's controller predicate so `youControl()` scopes.
        val projected = state.projectedState
        data class Suppressor(
            val ability: SuppressZoneChangeTriggers,
            val controllerId: EntityId,
            val departed: Boolean,
            /** Set for one that stops what the entries it saw cause, though it has left since. */
            val visit: DepartedEntryObservers.Visit? = null
        )
        val suppressors = mutableListOf<Suppressor>()
        for (permanentId in state.getBattlefield()) {
            val container = state.getEntity(permanentId) ?: continue
            if (container.hasHiddenText || projected.hasLostAllAbilities(permanentId)) continue
            val cardDef = container.get<CardComponent>()
                ?.let { cardRegistry.getCard(it.cardDefinitionId) } ?: continue
            for (ability in cardDef.script.staticAbilities.withTextChangesOf(state, permanentId)) {
                if (ability is SuppressZoneChangeTriggers) {
                    val controller = projected.getController(permanentId)
                        ?: container.get<ControllerComponent>()?.playerId ?: continue
                    suppressors.add(Suppressor(ability, controller, departed = false))
                }
            }
        }
        if (deaths.isNotEmpty()) {
            for (event in zoneChanges) {
                val lastKnown = event.lastKnown ?: continue
                if (!event.isBattlefieldDeparture || lastKnown.hadHiddenText || lastKnown.lostAllAbilities) continue
                val cardDef = (lastKnown.cardDefinitionId ?: state.getEntity(event.entityId)
                    ?.get<CardComponent>()?.cardDefinitionId)?.let { cardRegistry.getCard(it) } ?: continue
                for (ability in cardDef.script.staticAbilities.applyTextReplacement(lastKnown.textChanges)) {
                    if (ability is SuppressZoneChangeTriggers && ZoneChangeTriggerCause.DYING in ability.causes) {
                        suppressors.add(Suppressor(ability, lastKnown.controllerId ?: event.ownerId, departed = true))
                    }
                }
            }
        }
        for (visit in departedObservers.visits) {
            for (ability in visit.staticAbilities(state, cardRegistry)) {
                if (ability is SuppressZoneChangeTriggers && ZoneChangeTriggerCause.ENTERING in ability.causes) {
                    suppressors.add(Suppressor(ability, visit.controllerId, departed = true, visit = visit))
                }
            }
        }
        if (suppressors.isEmpty()) return

        // Whether suppressor [s] reaches abilities of [sourceId]: every ability when unscoped,
        // otherwise only those of a battlefield permanent matching `abilitiesOf` (Elesh Norn).
        val battlefield = state.getBattlefield().toSet()
        fun scopes(s: Suppressor, sourceId: EntityId): Boolean {
            val abilitiesOf = s.ability.abilitiesOf ?: return true
            return sourceId in battlefield && predicateEvaluator.matches(
                state, projected, sourceId, abilitiesOf, PredicateContext(controllerId = s.controllerId)
            )
        }

        val sourceVisits = departedObservers.visits.associateBy { it.entityId }
        fun scopesEntry(s: Suppressor, sourceId: EntityId): Boolean {
            val abilitiesOf = s.ability.abilitiesOf ?: return true
            val lastKnown = sourceVisits[sourceId]?.departure?.lastKnown ?: return scopes(s, sourceId)
            return predicateEvaluator.matchesSnapshot(
                state, lastKnown, abilitiesOf, PredicateContext(controllerId = s.controllerId), Zone.BATTLEFIELD
            )
        }

        // An entered permanent whose entry, for a trigger of [sourceId], is suppressed by at
        // least one active battlefield lock covering entering.
        val entryCache = HashMap<Pair<EntityId, Int>, Boolean>()
        fun isEntrySuppressed(entityId: EntityId, sourceId: EntityId): Boolean {
            val entered = entries[entityId] ?: return false
            return suppressors.withIndex().any { (i, s) ->
                (!s.departed || s.visit != null) && ZoneChangeTriggerCause.ENTERING in s.ability.causes &&
                    scopesEntry(s, sourceId) && entryCache.getOrPut(entityId to i) {
                        entered.any { (at, event) ->
                            s.visit?.saw(at, event) != false && matchesEntrant(
                                state, event, s.ability.filter, PredicateContext(controllerId = s.controllerId)
                            )
                        }
                    }
            }
        }

        // A death that, for a trigger of [sourceId] of the given [shape], is suppressed by at
        // least one lock covering dying: matched against the dead object's last-known information.
        val deathCache = HashMap<Pair<EntityId, Int>, Boolean>()
        fun isDeathSuppressed(entityId: EntityId, sourceId: EntityId, shape: DeathTriggerShape): Boolean {
            val death = deaths[entityId] ?: return false
            if (shape == DeathTriggerShape.FROM_ANYWHERE && sourceId == entityId) return false
            return suppressors.withIndex().any { (i, s) ->
                s.visit == null && ZoneChangeTriggerCause.DYING in s.ability.causes &&
                    (shape == DeathTriggerShape.LOOK_BACK || !s.departed) &&
                    scopes(s, sourceId) && deathCache.getOrPut(entityId to i) {
                        predicateEvaluator.matchesSnapshot(
                            state, death.lastKnown!!, s.ability.filter,
                            PredicateContext(controllerId = s.controllerId)
                        )
                    }
            }
        }

        val iterator = triggers.listIterator()
        while (iterator.hasNext()) {
            val trigger = iterator.next()
            val ctx = trigger.triggerContext
            if (enteredIds.isNotEmpty() && trigger.isEntryCaused()) {
                val captured = ctx.capturedEntityIds
                if (captured != null) {
                    // Batch trigger: strip the suppressed entries; drop the whole trigger if none
                    // of the permanents that caused it survive.
                    val survivors = captured.filterNot { isEntrySuppressed(it, trigger.sourceId) }
                    when {
                        survivors.isEmpty() -> iterator.remove()
                        survivors.size != captured.size ->
                            iterator.set(trigger.copy(triggerContext = ctx.copy(capturedEntityIds = survivors)))
                    }
                } else {
                    val triggeringId = ctx.triggeringEntityId ?: trigger.sourceId
                    if (isEntrySuppressed(triggeringId, trigger.sourceId)) iterator.remove()
                }
                continue
            }
            if (deaths.isEmpty()) continue
            val shape = deathTriggerShape(trigger.ability.trigger) ?: continue
            val causes = trigger.graveyardBatchCauseIds
            if (causes != null) {
                // Batched graveyard trigger: it still fires if any cause survives the lock (a
                // milled card, a noncreature artifact, an unsuppressed death).
                val survivors = causes.filterNot { isDeathSuppressed(it, trigger.sourceId, shape) }
                when {
                    survivors.isEmpty() -> iterator.remove()
                    survivors.size != causes.size -> iterator.set(
                        trigger.copy(
                            graveyardBatchCauseIds = survivors,
                            // "the total power of those creatures" counts only the deaths that
                            // still caused it.
                            triggerContext = if (ctx.diedBatchTotalPower == null) {
                                ctx.copy(capturedEntityIds = survivors)
                            } else ctx.copy(
                                diedBatchTotalPower = survivors.sumOf { deaths[it]?.lastKnown?.power ?: 0 }
                            )
                        )
                    )
                }
            } else {
                val triggeringId = ctx.triggeringEntityId ?: trigger.sourceId
                if (isDeathSuppressed(triggeringId, trigger.sourceId, shape)) iterator.remove()
            }
        }
    }

    /** How a trigger reacts to a death, for [suppressZoneChangeTriggers]'s dying lock. */
    private enum class DeathTriggerShape {
        /** A leaves-the-battlefield ability (dies, put into a graveyard from the battlefield, leaves). */
        LOOK_BACK,
        /** A "put into a graveyard from anywhere" ability — no look-back. */
        FROM_ANYWHERE
    }

    /** Whether [pattern] is one a death can fire, and how; null for every other pattern. */
    private fun deathTriggerShape(pattern: EventPattern): DeathTriggerShape? = when (pattern) {
        is EventPattern.ZoneChangeEvent -> when {
            pattern.from == Zone.BATTLEFIELD && pattern.excludeTo != Zone.GRAVEYARD &&
                (pattern.to == null || pattern.to == Zone.GRAVEYARD) -> DeathTriggerShape.LOOK_BACK
            pattern.from == null && pattern.to == Zone.GRAVEYARD -> DeathTriggerShape.FROM_ANYWHERE
            else -> null
        }
        is EventPattern.CreatureDealtDamageBySourceDiesEvent,
        is EventPattern.CreaturesYouControlDiedEvent -> DeathTriggerShape.LOOK_BACK
        is EventPattern.CardsPutIntoGraveyardEvent -> DeathTriggerShape.FROM_ANYWHERE
        is EventPattern.AnyOf -> pattern.events.mapNotNull { deathTriggerShape(it) }.minOrNull()
        else -> null
    }

    /** The captured permanents' copiable values at trigger time; see [TriggerContext.capturedEntitySnapshots]. */
    private fun copiableSnapshots(state: GameState, ids: List<EntityId>) =
        ids.mapNotNull { com.wingedsheep.engine.state.components.identity.captureCopiableSnapshot(state, it, cardRegistry) }

    private fun detectEventBasedDelayedTriggers(
        state: GameState,
        events: List<EngineGameEvent>,
        triggers: MutableList<PendingTrigger>
    ) {
        val eventBased = state.delayedTriggers.filter { it.trigger != null && !it.sourceWindowEnded(state) }
        if (eventBased.isEmpty()) return

        // A one-shot delayed trigger ([DelayedTriggeredAbility.fireOnce]) must fire at most
        // once even if several events in this batch match it — track which ids have already
        // produced a pending trigger this pass.
        val firedOnceIds = mutableSetOf<String>()
        // Simultaneous damage folds here as on the battlefield path ("whenever either of those
        // creatures deals combat damage" — Tamiyo, Field Researcher — triggers once on trample).
        val foldedSlots = mutableMapOf<List<Any?>, Int>()
        var damageInstruction = 0
        for ((eventIndex, event) in events.withIndex()) {
            if ((event is DamageDealtEvent && !event.continuesInstruction) ||
                (event is CreatureFoughtEvent && !event.continuesInstruction)) damageInstruction++
            for (delayed in eventBased) {
                fun referencesFor(id: EntityId?): com.wingedsheep.engine.handlers.ObjectReferenceEnvironment {
                    fun asOfEvent(entity: EntityId) = events.drop(eventIndex + 1).filterIsInstance<ZoneChangeEvent>()
                        .firstOrNull { it.entityId == entity }?.oldObject ?: state.objectRef(entity)
                    val triggering = if (event is ZoneChangeEvent && event.entityId == id)
                        TriggerContext.fromEvent(event).triggeringObject
                    else id?.let(::asOfEvent)
                    return delayed.objectReferences.copy(
                        captured = true, triggering = triggering,
                        damageSource = (event as? com.wingedsheep.engine.core.DamageDealtEvent)?.sourceId?.let(::asOfEvent),
                    )
                }
                if (delayed.fireOnce && delayed.id in firedOnceIds) continue
                val spec = delayed.trigger ?: continue
                // An any-of delayed trigger ("when you next cast an instant spell, cast a sorcery
                // spell, or activate a loyalty ability this turn" — Repeated Reverberation) fires
                // through the atom that matched, so the per-event shaping below reads that atom.
                val specEvent = matchedDelayedAtom(spec, event, delayed, state) ?: continue

                // Attack- and unblocked-attacker events each represent an entire declaration.
                // As for printed triggers, make one stack object per matching creature (CR 603.2c).
                val attackers = if (delayed.watchedEntityId == null) {
                    matcher.perAttackerFanOut(specEvent, spec.binding, event, delayed.sourceId, delayed.controllerId, state)
                } else null
                if (attackers != null) {
                    for (attackerId in attackers) {
                        if (delayed.fireOnce && delayed.id in firedOnceIds) continue
                        if (delayed.fireOnce) firedOnceIds.add(delayed.id)
                        triggers.add(
                            PendingTrigger(
                                ability = TriggeredAbility.create(
                                    id = AbilityId("delayed_${delayed.id}"),
                                    trigger = spec.event,
                                    binding = spec.binding,
                                    effect = delayed.effect,
                                    targetRequirement = delayed.targetRequirement,
                                    additionalTargetRequirements = delayed.additionalTargetRequirements
                                ),
                                sourceId = delayed.sourceId,
                                objectReferences = referencesFor(attackerId),
                                sourceName = delayed.sourceName,
                                controllerId = delayed.controllerId,
                                triggerContext = TriggerContext.fromEvent(event).copy(
                                    triggeringEntityId = attackerId,
                                    capturedEntitySnapshots = delayed.capturedEntitySnapshots.ifEmpty { null }
                                ),
                                consumesDelayedTriggerId = if (delayed.fireOnce) delayed.id else null,
                                carriedPipeline = delayed.carriedPipelineFor(state)
                            )
                        )
                    }
                    continue
                }

                // "Whenever a creature blocks this turn, its controller gets a poison counter"
                // (Noxious Assault). The filter-scoped, per-blocker block delayed trigger fans out one
                // trigger per matching declared blocker so `TriggeringEntity` names each blocker —
                // the same split the battlefield-resident ANY-binding block trigger makes (CR 603.2c).
                // The batch form ("one or more creatures block") falls through to the single trigger.
                if (specEvent is com.wingedsheep.sdk.scripting.EventPattern.BlockEvent && !specEvent.batch &&
                    event is com.wingedsheep.engine.core.BlockingRelationshipsEvent
                ) {
                    for (blockerId in matchingBlockers(specEvent, event, delayed.controllerId, delayed.sourceId, state)) {
                        if (delayed.fireOnce && delayed.id in firedOnceIds) continue
                        if (delayed.fireOnce) firedOnceIds.add(delayed.id)
                        triggers.add(
                            PendingTrigger(
                                ability = TriggeredAbility.create(
                                    id = AbilityId("delayed_${delayed.id}"),
                                    trigger = spec.event,
                                    binding = spec.binding,
                                    effect = delayed.effect,
                                    targetRequirement = delayed.targetRequirement,
                                    additionalTargetRequirements = delayed.additionalTargetRequirements
                                ),
                                sourceId = delayed.sourceId,
                                objectReferences = referencesFor(blockerId),
                                sourceName = delayed.sourceName,
                                controllerId = delayed.controllerId,
                                triggerContext = TriggerContext(
                                    triggeringEntityId = blockerId,
                                    capturedEntitySnapshots = delayed.capturedEntitySnapshots.ifEmpty { null }
                                ),
                                consumesDelayedTriggerId = if (delayed.fireOnce) delayed.id else null,
                                carriedPipeline = delayed.carriedPipelineFor(state)
                            )
                        )
                    }
                    continue
                }

                // "…whenever this creature blocks or becomes blocked by a creature this combat, that
                // creature gains first strike" (Goblin Flotilla). Like the battlefield-resident
                // form, this fans out one trigger per combat partner so `TriggeringEntity` names
                // the *partner* — the creature the rider actually acts on — rather than the watched
                // creature itself.
                // A filtered "becomes blocked by" watches the attacker side only (Zombie Boa).
                val paired = specEvent as? EventPattern.BlocksOrBecomesBlockedByEvent
                val blockedBy = (specEvent as? EventPattern.BecomesBlockedEvent)?.takeIf {
                    it.filter != null && !it.oncePerCombat && spec.binding == TriggerBinding.SELF
                }
                if ((paired != null || blockedBy != null) &&
                    event is com.wingedsheep.engine.core.BlockingRelationshipsEvent &&
                    delayed.watchedEntityId != null
                ) {
                    val watched = delayed.watchedEntityId
                    val partners = mutableListOf<EntityId>()
                    if (paired != null && watched !in event.enteredBlockers) event.blockers[watched]?.let { partners.addAll(it) }
                    for ((blockerId, attackerIds) in event.blockers) {
                        if (attackerIds.contains(watched)) partners.add(blockerId)
                    }
                    val matchingPartners = partners.distinct().filter { partnerId ->
                        val partnerFilter = paired?.partnerFilter ?: blockedBy?.filter
                        partnerFilter == null || predicateEvaluator.matches(
                                state, state.projectedState, partnerId, partnerFilter,
                                PredicateContext(controllerId = delayed.controllerId, sourceId = delayed.sourceId)
                            )
                    }
                    val firingPartners = if (paired?.oncePerCombat == true) matchingPartners.take(1) else matchingPartners
                    for (partnerId in firingPartners) {
                        val captured = if (paired?.oncePerCombat == true) matchingPartners else listOf(watched, partnerId)
                        if (delayed.fireOnce && delayed.id in firedOnceIds) continue
                        if (delayed.fireOnce) firedOnceIds.add(delayed.id)
                        triggers.add(
                            PendingTrigger(
                                ability = TriggeredAbility.create(
                                    id = AbilityId("delayed_${delayed.id}"),
                                    trigger = spec.event,
                                    binding = spec.binding,
                                    effect = delayed.effect,
                                    targetRequirement = delayed.targetRequirement,
                                    additionalTargetRequirements = delayed.additionalTargetRequirements
                                ),
                                sourceId = delayed.sourceId,
                                objectReferences = referencesFor(partnerId),
                                sourceName = delayed.sourceName,
                                controllerId = delayed.controllerId,
                                triggerContext = TriggerContext(
                                    triggeringEntityId = partnerId,
                                    capturedEntityIds = captured,
                                    capturedObjects = captured.mapNotNull { state.objectRef(it) },
                                    capturedEntitySnapshots = delayed.capturedEntitySnapshots.ifEmpty { null }
                                ),
                                consumesDelayedTriggerId = if (delayed.fireOnce) delayed.id else null,
                                carriedPipeline = delayed.carriedPipelineFor(state)
                            )
                        )
                    }
                    continue
                }

                // A cast watcher scopes the caster, not the triggering object: the spell stays the
                // triggering entity (and the caster the triggering player) of a player-watched cast.
                // Likewise a damaged-creature-dies watcher scopes the damaging source: the dying
                // creature stays the triggering entity ("its controller loses 2 life").
                val watchedTriggering = delayed.watchedEntityId
                    .takeUnless {
                        specEvent is com.wingedsheep.sdk.scripting.EventPattern.SpellCastEvent ||
                            specEvent is com.wingedsheep.sdk.scripting.EventPattern.NthSpellCastEvent ||
                            specEvent is com.wingedsheep.sdk.scripting.EventPattern.CreatureDealtDamageBySourceDiesEvent
                    }
                // Match the battlefield observer's binding: a source-filtered damage trigger's
                // "it" is the damage source, while the recipient remains a separate trigger fact.
                val eventContext = TriggerContext.fromEvent(event).let { context ->
                    if (specEvent is EventPattern.PlayerLostGameEvent && specEvent.capture != null &&
                        event is com.wingedsheep.engine.core.PlayerLostEvent
                    ) event.captured[delayed.id].orEmpty().let { captured ->
                        context.copy(capturedEntityIds = captured.map { it.entityId }, capturedEntitySnapshots = captured)
                    } else if (specEvent is EventPattern.DiscardEvent && specEvent.batch && event is CardsDiscardedEvent) {
                        // "Return those cards" follows only this discard's matching objects, and
                        // stops following each once it moves again (Pure Intentions).
                        val cards = matcher.matchingDiscardedCards(
                            specEvent, event, delayed.sourceId, delayed.controllerId, state
                        )
                        context.copy(
                            capturedEntityIds = cards,
                            capturedObjects = cards.mapNotNull { id ->
                                nextMoveAfter(events, eventIndex, id)?.oldObject ?: state.objectRef(id)
                            }
                        )
                    } else if (specEvent is com.wingedsheep.sdk.scripting.EventPattern.DealsDamageEvent &&
                        specEvent.sourceFilter != null && event is DamageDealtEvent && event.sourceId != null
                    ) context.copy(
                        triggeringEntityId = event.sourceId,
                        triggeringPlayerId = event.targetId.takeIf { it in state.turnOrder },
                        triggeringLastKnownSnapshot = event.sourceLastKnown,
                    ) else context
                }
                if (delayed.fireOnce) firedOnceIds.add(delayed.id)
                val pending = PendingTrigger(
                    ability = TriggeredAbility.create(
                        id = AbilityId("delayed_${delayed.id}"),
                        trigger = spec.event,
                        binding = spec.binding,
                        effect = delayed.effect,
                        targetRequirement = delayed.targetRequirement,
                        additionalTargetRequirements = delayed.additionalTargetRequirements
                    ),
                    sourceId = delayed.sourceId,
                    objectReferences = referencesFor(watchedTriggering ?: eventContext.triggeringEntityId),
                    sourceName = delayed.sourceName,
                    controllerId = delayed.controllerId,
                    triggerContext = eventContext.copy(
                        triggeringEntityId = watchedTriggering ?: eventContext.triggeringEntityId,
                        capturedEntitySnapshots = delayed.capturedEntitySnapshots.ifEmpty { eventContext.capturedEntitySnapshots }
                    ).withAttackersAgainstYou(specEvent, event, delayed.sourceId, delayed.controllerId, state),
                    consumesDelayedTriggerId = if (delayed.fireOnce) delayed.id else null,
                    carriedPipeline = delayed.carriedPipelineFor(state)
                )
                triggers.addAll(foldSimultaneousEvents(state, listOf(pending), event, triggers, foldedSlots, damageInstruction))
            }
        }
    }

    /** Bare "blocks" fires once per new blocker. "Blocks a creature" fires once per new pair. */
    private fun matchingBlockers(
        spec: EventPattern.BlockEvent,
        event: com.wingedsheep.engine.core.BlockingRelationshipsEvent,
        controllerId: EntityId,
        sourceId: EntityId,
        state: GameState
    ): List<EntityId> {
        val context = PredicateContext(controllerId = controllerId, sourceId = sourceId)
        val projected = state.projectedState
        val filter = spec.filter
        val attackers = spec.attackerFilter
        if (attackers == null) return event.newBlockers.filter {
            filter == null || predicateEvaluator.matches(state, projected, it, filter, context)
        }
        return buildList {
            for ((blocker, blocked) in event.blockers) {
                if (blocker in event.enteredBlockers) continue
                if (filter != null && !predicateEvaluator.matches(state, projected, blocker, filter, context)) continue
                val pairContext = context.copy(triggeringEntityId = blocker)
                for (attacker in blocked) {
                    if (predicateEvaluator.matches(state, projected, attacker, attackers, pairContext)) add(blocker)
                }
            }
        }
    }

    /**
     * Match an event against a delayed-trigger TriggerSpec.
     *
     * Two scoping modes:
     *  - **Entity-scoped** (`watchedEntityId != null`): the trigger watches one concrete entity —
     *    DealsDamageEvent (scoped on damage source), DamageReceivedEvent (scoped on the damaged
     *    entity) and ZoneChangeEvent ("when *that* creature dies this turn"). The spec's GameObjectFilter is not applied; the watched entity is the scope.
     *    CreatureDealtDamageBySourceDiesEvent is scoped on the *damaging* creature instead ("whenever a
     *    creature dealt damage by that creature dies this turn" — Touch of Moonglove).
     *  - **Filter-scoped** (`watchedEntityId == null`): the trigger watches a *group* described by
     *    the spec's GameObjectFilter + TriggerBinding — the attack-declaration events ("when you next
     *    attack this turn"), DamageReceivedEvent ("whenever a creature an opponent controls is dealt
     *    damage this turn") and ZoneChangeEvent ("whenever a creature you control enters this turn").
     *    These delegate to the shared [TriggerMatcher] so they behave identically to battlefield
     *    triggers, honoring the filter (including its controller predicate) and binding.
     */
    /**
     * The event pattern of [delayed]'s trigger that [event] matches — the trigger's own pattern,
     * or for a disjunction the first of its atoms that matches, each atom scoped exactly as it
     * would be on its own. Null when nothing matches.
     */
    private fun matchedDelayedAtom(
        spec: com.wingedsheep.sdk.scripting.TriggerSpec,
        event: EngineGameEvent,
        delayed: DelayedTriggeredAbility,
        state: GameState
    ): com.wingedsheep.sdk.scripting.EventPattern? {
        val pattern = spec.event
        if (pattern is com.wingedsheep.sdk.scripting.EventPattern.AnyOf) {
            return pattern.events.indices.firstNotNullOfOrNull { index ->
                val atom = spec.copy(event = pattern.events[index], binding = pattern.bindingAt(index, spec.binding))
                matchedDelayedAtom(atom, event, delayed, state)
            }
        }
        return pattern.takeIf {
            matchesEventForWatchedEntity(spec, event, delayed.watchedEntityId, delayed.watchedRecipientId, delayed.id, delayed.sourceId, delayed.controllerId, state, delayed.watchedObject, delayed.watchedRecipientObject)
        }
    }

    /**
     * Whether [entityId] is still the object [watched] names. An object no longer on the battlefield
     * (the damage that killed it) is still judged the same if that was its only move; one back on the
     * battlefield, or one that left again since, is a new object (CR 400.7). No recorded identity
     * always matches, and so does a token that has ceased to exist.
     */
    private fun isWatchedObject(
        entityId: EntityId,
        watched: com.wingedsheep.engine.state.ObjectRef?,
        state: GameState,
    ): Boolean {
        if (watched == null) return true
        val current = state.objectRef(entityId) ?: return true
        if (current == watched) return true
        return entityId !in state.getBattlefield() && state.successorZone(watched) != null
    }

    /**
     * Whether [event] is a cast the watched entity of a spell-cast delayed trigger scopes in: a
     * watched player is the caster; a watched card is the spell itself, still the object that card
     * became by its next zone change when [watched] recorded its identity.
     */
    private fun isWatchedCast(
        event: EngineGameEvent,
        watchedEntityId: EntityId,
        watched: com.wingedsheep.engine.state.ObjectRef?,
        state: GameState,
    ): Boolean {
        val cast = event as? SpellCastEvent ?: return false
        if (watchedEntityId in state.turnOrder) return cast.casterId == watchedEntityId
        return cast.spellEntityId == watchedEntityId &&
            (watched == null || state.successorZone(watched)?.zoneType == Zone.STACK)
    }

    private fun matchesEventForWatchedEntity(
        spec: com.wingedsheep.sdk.scripting.TriggerSpec,
        event: EngineGameEvent,
        watchedEntityId: EntityId?,
        watchedRecipientId: EntityId?,
        delayedId: String,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState,
        watchedObject: com.wingedsheep.engine.state.ObjectRef? = null,
        watchedRecipientObject: com.wingedsheep.engine.state.ObjectRef? = null
    ): Boolean {
        val specEvent = spec.event
        return when (specEvent) {
            is EventPattern.PlayerLostGameEvent -> event is com.wingedsheep.engine.core.PlayerLostEvent &&
                (watchedEntityId == null || watchedEntityId == event.playerId) &&
                matcher.matchesTrigger(specEvent, spec.binding, event, sourceId, controllerId, state)
            is EventPattern.UntapEvent ->
                if (watchedEntityId != null) event is UntappedEvent && event.entityId == watchedEntityId &&
                    isWatchedObject(watchedEntityId, watchedObject, state)
                else matcher.matchesTrigger(specEvent, spec.binding, event, sourceId, controllerId, state)
            is EventPattern.Variant ->
                if (watchedEntityId != null) {
                    isWatchedObject(watchedEntityId, watchedObject, state) &&
                        matcher.matchesTrigger(specEvent, TriggerBinding.SELF, event, watchedEntityId, controllerId, state)
                } else matcher.matchesTrigger(specEvent, spec.binding, event, sourceId, controllerId, state)
            // In "whenever that creature attacks", SELF refers to the watched permanent. Keep
            // the delayed trigger's actual source and controller for the stack object (CR 603.7).
            is EventPattern.AttackEvent ->
                if (watchedEntityId != null) {
                    isWatchedObject(watchedEntityId, watchedObject, state) &&
                        matcher.matchesTrigger(specEvent, TriggerBinding.SELF, event, watchedEntityId, controllerId, state)
                } else matcher.matchesTrigger(specEvent, spec.binding, event, sourceId, controllerId, state)
            is EventPattern.DiscardEvent ->
                specEvent.batch && event is CardsDiscardedEvent &&
                    (watchedEntityId == null || watchedEntityId == event.playerId) &&
                    matcher.matchesTrigger(specEvent, spec.binding, event, sourceId, controllerId, state)
            // Whole-declaration triggers remain player-scoped.
            is com.wingedsheep.sdk.scripting.EventPattern.YouAttackEvent,
            is com.wingedsheep.sdk.scripting.EventPattern.CreaturesAttackYouEvent,
            is com.wingedsheep.sdk.scripting.EventPattern.CreaturesAttackYourOpponentEvent ->
                matcher.matchesTrigger(specEvent, spec.binding, event, sourceId, controllerId, state)
            // Spell-cast delayed triggers ("whenever you cast a [filtered] spell this turn, …",
            // Rediscover the Way chapter III) are filter-scoped: delegate to the canonical
            // spell-cast matcher so the spell filter and casting-player predicate are honored.
            // A watched entity on a cast trigger is the one player it watches — "that player gets
            // two rad counters whenever they cast a spell" (Nuka-Nuke Launcher) — or the one card
            // it watches: "when you cast that card this turn" (Havengul Lich) fires only for the
            // spell that card became by its very next zone change (CR 400.7), so the same card
            // cast again after another move is a new object and doesn't match.
            // "When you cast a spell with the chosen name for the first time this turn" (Medomai's
            // Prophecy III) is the ordinal form: the canonical matcher counts the caster's matching
            // casts this turn, including any made before the delayed trigger existed.
            is com.wingedsheep.sdk.scripting.EventPattern.SpellCastEvent,
            is com.wingedsheep.sdk.scripting.EventPattern.NthSpellCastEvent ->
                (watchedEntityId == null || isWatchedCast(event, watchedEntityId, watchedObject, state)) &&
                    matcher.matchesTrigger(specEvent, spec.binding, event, sourceId, controllerId, state)
            is com.wingedsheep.sdk.scripting.EventPattern.SpellCopiedEvent ->
                matcher.matchesTrigger(specEvent, spec.binding, event, sourceId, controllerId, state)
            // Ability-activation delayed triggers ("when you next activate an exhaust ability that
            // isn't a mana ability this turn, …", Pit Automaton) are player-scoped, not
            // entity-scoped: there is no watched permanent, so delegate to the canonical matcher so
            // the player scope and the exhaust / mana-ability clauses behave identically to a
            // battlefield-resident "whenever you activate …" trigger.
            is com.wingedsheep.sdk.scripting.EventPattern.AbilityActivatedEvent ->
                matcher.matchesTrigger(specEvent, spec.binding, event, sourceId, controllerId, state)
            is com.wingedsheep.sdk.scripting.EventPattern.DealsDamageEvent -> {
                if (event !is com.wingedsheep.engine.core.DamageDealtEvent) return false
                if (watchedEntityId != null && event.sourceId != watchedEntityId) return false
                // Only the source object the trigger was created for: a blinked creature is a new
                // object (CR 400.7). One already gone (it died dealing this damage) stays it.
                if (watchedEntityId != null && !isWatchedObject(watchedEntityId, watchedObject, state)) return false
                // Recipient-scoped ("…to *that player* this turn"): the damaged entity must be
                // the baked recipient. The spec's recipient filter still applies on top.
                if (watchedRecipientId != null && event.targetId != watchedRecipientId) return false
                // Only the recipient object the trigger was created for (CR 400.7): the same card
                // back on the battlefield is a new object. One already gone (killed by this
                // damage) stays it.
                if (watchedRecipientId != null && !isWatchedObject(watchedRecipientId, watchedRecipientObject, state)) return false
                matcher.matchesDealsDamageTrigger(specEvent, event, state, controllerId, sourceId)
            }
            // "Until end of turn, whenever a creature an opponent controls is dealt damage, destroy
            // it" (Green Dragon). The recipient form only — the per-source form ("a source deals
            // damage to …") has no delayed reading. Entity-scoped: the damaged entity must be the
            // watched one. Filter-scoped: the canonical matcher applies the recipient filter, and
            // the damaged permanent is the triggering entity (TriggerContext.fromEvent).
            // Simultaneous combat damage to one recipient folds into one trigger below (CR 603.2c).
            is com.wingedsheep.sdk.scripting.EventPattern.DamageReceivedEvent -> {
                if (event !is com.wingedsheep.engine.core.DamageDealtEvent || specEvent.source != null) return false
                if (watchedEntityId != null) {
                    if (!matcher.matchesDamageType(specEvent.damageType, event)) return false
                    // Only the object the trigger was created for (CR 400.7): the same card back on
                    // the battlefield is a new object. One already gone (killed by this damage) stays it.
                    event.targetId == watchedEntityId && isWatchedObject(watchedEntityId, watchedObject, state)
                } else matcher.matchesTrigger(specEvent, spec.binding, event, sourceId, controllerId, state)
            }
            // "When damage is prevented this way": fires only for this delayed trigger's own
            // shield, matched by the linkId echoed back on the DamagePreventedEvent.
            is com.wingedsheep.sdk.scripting.EventPattern.DamagePreventedEvent -> {
                event is com.wingedsheep.engine.core.DamagePreventedEvent &&
                    if (specEvent.player == null) event.linkId == delayedId
                    else matcher.matchesTrigger(specEvent, spec.binding, event, sourceId, controllerId, state)
            }
            // "When you play a card this way": fires only for the may-play permission that this
            // delayed trigger is linked to, matched by the linkId echoed on the event.
            is com.wingedsheep.sdk.scripting.EventPattern.CardPlayedFromPermissionEvent -> {
                event is com.wingedsheep.engine.core.CardPlayedFromPermissionEvent && event.linkId == delayedId
            }
            // "Whenever a creature dealt damage by *that creature* dies this turn, …" (Touch of
            // Moonglove): a spell-made watcher of a death, scoped by who damaged the dying creature.
            // The damaging source is the watched object, read off the dying creature's
            // last-known damage record, so a watched creature that dies in the same combat as its
            // victim still counts (CR 603.10a look-back) and a watched creature that has since
            // become a new object counts only the hits its old object dealt (CR 400.7). Only the
            // entity-scoped form exists as a delayed trigger. The dying object must have been a
            // creature, read with `dyingFilter` off its LKI.
            is com.wingedsheep.sdk.scripting.EventPattern.CreatureDealtDamageBySourceDiesEvent -> {
                if (event !is ZoneChangeEvent || event.toZone != Zone.GRAVEYARD || !event.isBattlefieldDeparture) return false
                val watched = watchedEntityId ?: return false
                val damageSources = event.lastKnown?.damageSources ?: return false
                val sourceFilter = specEvent.sourceFilter
                damageSources.any {
                    it.dealtBy(watched, watchedObject) && (sourceFilter == null || it.matches(sourceFilter, controllerId, state))
                } && matcher.matchesZoneChangeTrigger(
                    com.wingedsheep.sdk.scripting.EventPattern.ZoneChangeEvent(
                        filter = specEvent.dyingFilter ?: com.wingedsheep.sdk.scripting.GameObjectFilter.Creature,
                        from = Zone.BATTLEFIELD,
                        to = Zone.GRAVEYARD
                    ),
                    com.wingedsheep.sdk.scripting.TriggerBinding.ANY, event, sourceId, controllerId, state
                )
            }
            is com.wingedsheep.sdk.scripting.EventPattern.ZoneChangeEvent -> {
                if (event !is ZoneChangeEvent) return false
                if (watchedEntityId != null) {
                    // A watched object can have an additional qualifier (for example, a
                    // counter at death). Use the departure snapshot for those characteristics.
                    if (event.entityId != watchedEntityId) return false
                    // Only the object the trigger was created for (CR 400.7): the same card back
                    // from another zone is a new object.
                    if (watchedObject != null && event.oldObject != null && event.oldObject != watchedObject) return false
                    if (specEvent.from != null && event.fromZone != specEvent.from) return false
                    if (specEvent.to != null && event.toZone != specEvent.to) return false
                    if (specEvent.excludeTo != null && event.toZone == specEvent.excludeTo) return false
                    specEvent.filter == com.wingedsheep.sdk.scripting.GameObjectFilter.Any ||
                        matcher.matchesZoneChangeTrigger(specEvent, com.wingedsheep.sdk.scripting.TriggerBinding.ANY,
                            event, sourceId, controllerId, state)
                } else {
                    // Filter-scoped: "whenever a creature you control enters this turn". There is no
                    // single watched entity, so the spec's GameObjectFilter and TriggerBinding are
                    // what scope the trigger. Delegate to the canonical zone-change matcher so it
                    // behaves identically to a battlefield-resident "whenever a [filtered] permanent
                    // enters/leaves" trigger (Thunder of Unity chapters II/III).
                    matcher.matchesZoneChangeTrigger(specEvent, spec.binding, event, sourceId, controllerId, state)
                }
            }
            // Entity-scoped control-change delayed trigger ("when you lose control of *that*
            // permanent this turn", Stolen Uniform). The watched entity is the permanent; the
            // [com.wingedsheep.sdk.scripting.ControlChangeDirection] selects which side of the
            // change relative to this trigger's controller:
            //  - LOST: fires when the *old* controller was this trigger's controller.
            //  - GAINED: fires when the *new* controller is this trigger's controller.
            is com.wingedsheep.sdk.scripting.EventPattern.ControlChangeEvent -> {
                if (event !is com.wingedsheep.engine.core.ControlChangedEvent) return false
                if (event.oldControllerId == event.newControllerId) return false
                if (watchedEntityId != null && event.permanentId != watchedEntityId) return false
                when (specEvent.direction) {
                    com.wingedsheep.sdk.scripting.ControlChangeDirection.LOST ->
                        event.oldControllerId == controllerId
                    com.wingedsheep.sdk.scripting.ControlChangeDirection.GAINED ->
                        event.newControllerId == controllerId
                }
            }
            // "Whenever a creature blocks this turn" (Noxious Assault). Filter-scoped only — a
            // watched creature has its own SELF `blocks()` trigger.
            // Which blockers it fires for is decided by the per-blocker fan-out above.
            is com.wingedsheep.sdk.scripting.EventPattern.BlockEvent -> {
                if (event !is com.wingedsheep.engine.core.BlockingRelationshipsEvent) return false
                if (watchedEntityId != null) return false
                matchingBlockers(specEvent, event, controllerId, sourceId, state).isNotEmpty()
            }
            // CR 509.3c: the watched attacker became blocked, once regardless of the number
            // of blockers (including zero if a spell made it blocked).
            is EventPattern.BecomesBlockedEvent -> {
                if (event !is com.wingedsheep.engine.core.BlockingRelationshipsEvent) return false
                val watched = watchedEntityId ?: return false
                if (!isWatchedObject(watched, watchedObject, state)) return false
                if (specEvent.filter == null) watched in event.newlyBlockedAttackers
                else spec.binding == TriggerBinding.SELF && !specEvent.oncePerCombat &&
                    event.blockers.values.any { watched in it }
            }
            // Goblin Flotilla's "this combat" rider. Entity-scoped: the watched creature must be
            // in combat with somebody; which partners it fired for is decided by the fan-out above.
            is com.wingedsheep.sdk.scripting.EventPattern.BlocksOrBecomesBlockedByEvent -> {
                if (event !is com.wingedsheep.engine.core.BlockingRelationshipsEvent) return false
                val watched = watchedEntityId ?: return false
                if (specEvent.oncePerCombat && specEvent.partnerFilter == null &&
                    watched !in event.newBlockers && watched !in event.newlyBlockedAttackers) return false
                (event.blockers.containsKey(watched) && watched !in event.enteredBlockers) ||
                    event.blockers.values.any { it.contains(watched) }
            }
            // "This turn, when target creature you control attacks and isn't blocked, …" — the
            // Fallen Empires Delif's artifacts. Entity-scoped: the watched creature is the one
            // whose unblocked attack the delayed trigger is waiting for, so the CR 509.3g test
            // runs against it rather than against the artifact that created the trigger.
            is com.wingedsheep.sdk.scripting.EventPattern.BecomesUnblockedEvent -> {
                if (event !is com.wingedsheep.engine.core.BlockersDeclaredEvent) return false
                if (watchedEntityId != null) matcher.isUnblockedBy(event, watchedEntityId, state)
                else matcher.matchesTrigger(specEvent, spec.binding, event, sourceId, controllerId, state)
            }
            else -> false
        }
    }

    /**
     * [live] as [event] is judged. Whether a source on the battlefield has a conditional self-granted
     * ability ("as long as you control a Cleric, this has 'whenever a creature you control dies, …'")
     * is decided by the state before a departure (CR 603.10a), or right after an entry or a targeting
     * (CR 603.10), and the event carries what it was ([ConditionalSelfGrants.frozenBy]). Swaps each
     * observer's live grants for the frozen ones, and adds the observers that have lost theirs since —
     * they hold no live ability in this event's category, so the index missed them. [liveOnly] when
     * [live] is a narrower set than that category, such as one permanent's attachments.
     */
    private fun entriesAsOf(
        state: GameState,
        event: EngineGameEvent,
        live: List<TriggerIndex.IndexedEntity>,
        liveOnly: Boolean = false,
    ): List<TriggerIndex.IndexedEntity> {
        val (kind, observers) = ConditionalSelfGrants.frozenBy(event) ?: return live
        return withFrozenGrants(state, live, observers, kind, liveOnly)
    }

    /**
     * [live] plus every conditional self-granted ability a source had at any of [events]. For a batch
     * detector, which then asks [ConditionalSelfGrants.hadAt] of each event it matches.
     */
    private fun entriesAsOfAny(
        state: GameState,
        events: List<EngineGameEvent>,
        live: List<TriggerIndex.IndexedEntity>,
    ): List<TriggerIndex.IndexedEntity> {
        val frozen = events.mapNotNull(ConditionalSelfGrants::frozenBy).distinct()
        if (frozen.isEmpty()) return live
        val liveIds = live.associate { entry -> entry.entityId to entry.abilities.map { it.id } }
        val hadAtSomePoint = frozen.flatMap { it.second.entries }.groupBy({ it.key }, { it.value })
            .mapValues { (id, ids) -> (liveIds[id].orEmpty() + ids.flatten()).distinct() }
        return withFrozenGrants(state, live, hadAtSomePoint, frozen.first().first)
    }

    private fun withFrozenGrants(
        state: GameState,
        live: List<TriggerIndex.IndexedEntity>,
        observers: Map<EntityId, List<AbilityId>>,
        kind: ConditionalSelfGrants.Kind,
        liveOnly: Boolean = false,
    ): List<TriggerIndex.IndexedEntity> {
        val result = live.mapTo(ArrayList(live.size + observers.size)) { entry ->
            val frozen = observers[entry.entityId] ?: return@mapTo entry
            entry.copy(abilities = ConditionalSelfGrants.lookBack(
                entry.abilities, entry.cardComponent.cardDefinitionId, frozen, cardRegistry, kind,
                TextChanges.of(state, entry.entityId)
            ))
        }
        if (liveOnly) return result
        val battlefield = state.getBattlefield()
        for ((observerId, frozen) in observers) {
            if (frozen.isEmpty() || live.any { it.entityId == observerId } || observerId !in battlefield) continue
            val cardComponent = state.getEntity(observerId)?.get<CardComponent>() ?: continue
            val controllerId = state.projectedState.getController(observerId) ?: continue
            val abilities = ConditionalSelfGrants.lookBack(
                emptyList(), cardComponent.cardDefinitionId, frozen, cardRegistry, kind, TextChanges.of(state, observerId)
            )
            if (abilities.isNotEmpty()) result += TriggerIndex.IndexedEntity(observerId, cardComponent, controllerId, abilities)
        }
        return result
    }

    // Per-ability halves of [detectTriggersForEvent], kept out of its body so it stays below HotSpot's
    // 8000-byte limit for JIT compilation (see MethodSizeTest).

    /** Adds the pending trigger(s) of an [ability] that [event] is already known to have matched. */
    private fun addMatchedTriggers(
        state: GameState,
        projected: ProjectedState,
        event: EngineGameEvent,
        entry: TriggerIndex.IndexedEntity,
        ability: TriggeredAbility,
        samePlayerDrawsLaterInBatch: Int,
        triggers: MutableList<PendingTrigger>,
    ) {
        val entityId = entry.entityId
        val cardComponent = entry.cardComponent
        val controllerId = entry.controllerId
        // A disjunctive trigger (`Triggers.or`) expands like the atom this event matched: "whenever a
        // creature you control attacks or enters attacking" (Arni Metalbrow) fires once per attacker,
        // with that attacker as the triggering entity, exactly as its bare `attacks()` atom would.
        val trigger = matcher.matchedAtom(ability.trigger, ability.binding, event, entityId, controllerId, state)
        if (!addCombatFanOutTriggers(state, projected, event, entry, ability, trigger, triggers)) {
            addNonCombatTriggers(state, projected, event, entry, ability, trigger, samePlayerDrawsLaterInBatch, triggers)
        }
    }

    /**
     * The attack / block shapes that fan out per creature in the declaration. Returns whether
     * [trigger] was one of them, even if it added nothing.
     */
    private fun addCombatFanOutTriggers(
        state: GameState,
        projected: ProjectedState,
        event: EngineGameEvent,
        entry: TriggerIndex.IndexedEntity,
        ability: TriggeredAbility,
        trigger: EventPattern,
        triggers: MutableList<PendingTrigger>,
    ): Boolean {
        val entityId = entry.entityId
        val cardComponent = entry.cardComponent
        val controllerId = entry.controllerId
        // For "whenever a creature attacks" (AttackEvent with ANY binding),
        // create one trigger per attacking creature (Rule 603.2c)
        // "Whenever another creature attacks" (OTHER) expands the same way, minus the source.
        if (trigger is EventPattern.AttackEvent &&
            (ability.binding == TriggerBinding.ANY || ability.binding == TriggerBinding.OTHER) &&
            event is AttackersDeclaredEvent) {
            for (attackerId in matcher.matchingAttackers(
                trigger, ability.binding, event, entityId, controllerId, state
            )) {
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = entityId,
                        sourceName = cardComponent.name,
                        controllerId = controllerId,
                        triggerContext = TriggerContext(
                            triggeringEntityId = attackerId,
                            capturedAttackerDefenders = state.getEntity(attackerId)
                                ?.get<com.wingedsheep.engine.state.components.combat.AttackingComponent>()
                                ?.let { mapOf(attackerId to it.defenderId) }
                        )
                    )
                )
            }
        }
        // For "whenever a creature you control becomes blocked" (BecomesBlockedEvent with ANY binding),
        // create one trigger per blocked creature controlled by the ability's controller.
        // If a filter is set (e.g., "whenever a Beast becomes blocked"), match any blocked
        // creature matching the filter regardless of controller.
        // "Whenever another Goblin you control becomes blocked" (OTHER, Ib Halfheart) expands
        // the same way, minus the source.
        else if (trigger is EventPattern.BecomesBlockedEvent &&
            (ability.binding == TriggerBinding.ANY || ability.binding == TriggerBinding.OTHER) &&
            event is com.wingedsheep.engine.core.BlockingRelationshipsEvent) {
            val creatureFilter = trigger.filter
            fun matchesAttacker(id: EntityId): Boolean {
                if (ability.binding == TriggerBinding.OTHER && id == entityId) return false
                return if (creatureFilter == null) projected.getController(id) == controllerId
                else predicateEvaluator.matches(
                    state, projected, id, creatureFilter,
                    PredicateContext(controllerId = controllerId, sourceId = entityId)
                )
            }
            val blockedAttackers = event.newlyBlockedAttackers
            // The separate defending seats declare one simultaneous set of blocks.
            // Blocks created by a later effect are a new event and can trigger again.
            if (trigger.oncePerCombat && event is com.wingedsheep.engine.core.BlockersDeclaredEvent &&
                state.getBattlefield().any { id ->
                    id !in blockedAttackers &&
                        state.getEntity(id)?.has<com.wingedsheep.engine.state.components.combat.BlockedComponent>() == true &&
                        matchesAttacker(id)
                }) return true

            for (attackerId in blockedAttackers) {
                if (!matchesAttacker(attackerId)) continue
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = entityId,
                        sourceName = cardComponent.name,
                        controllerId = controllerId,
                        triggerContext = TriggerContext(triggeringEntityId = attackerId)
                    )
                )
                if (trigger.oncePerCombat) break
            }
        }
        // For "whenever a creature [you control] blocks" (BlockEvent with ANY binding),
        // create one trigger per matching blocker.
        else if (trigger is EventPattern.BlockEvent && ability.binding == TriggerBinding.ANY &&
            event is com.wingedsheep.engine.core.BlockingRelationshipsEvent) {
            val blockTrigger = trigger
            val blockFilter = blockTrigger.filter
            // "one or more … block" (batch): a block declaration is one simultaneous
            // event, so fire once if any declared blocker matches, and never on a
            // declaration with no matching blocker (CR 603.2c). No single blocker is
            // "the" triggering creature. With several defending players each declares
            // in turn (CR 802.4), but the step's blocks are still one "creatures block"
            // — so a matching creature already blocking from an earlier declaration
            // means this ability has already triggered this step.
            val blockerIds = if (!blockTrigger.batch) {
                matchingBlockers(blockTrigger, event, controllerId, entityId, state)
            } else {
                val blockerMatches = { blockerId: EntityId ->
                    blockFilter == null || predicateEvaluator.matches(
                        state, projected, blockerId, blockFilter,
                        PredicateContext(controllerId = controllerId, sourceId = entityId)
                    )
                }
                val alreadyTriggered = state.getBattlefield().any { id ->
                    id !in event.blockers &&
                        state.getEntity(id)?.has<BlockingComponent>() == true &&
                        blockerMatches(id)
                }
                if ((event is com.wingedsheep.engine.core.BlocksCreatedEvent || !alreadyTriggered) && event.newBlockers.any(blockerMatches)) {
                    triggers.add(
                        PendingTrigger(
                            ability = ability,
                            sourceId = entityId,
                            sourceName = cardComponent.name,
                            controllerId = controllerId,
                            triggerContext = TriggerContext()
                        )
                    )
                }
                emptyList()
            }
            for (blockerId in blockerIds) {
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = entityId,
                        sourceName = cardComponent.name,
                        controllerId = controllerId,
                        triggerContext = TriggerContext(triggeringEntityId = blockerId)
                    )
                )
            }
        }
        // For "whenever this creature blocks a [filter]" (BlockEvent with SELF binding +
        // attackerFilter), create one trigger per blocked attacker matching the filter.
        // triggeringEntityId = the blocked attacker. Skystinger pattern. Under ATTACHED
        // ("whenever equipped creature blocks a creature", Shield of the Righteous) the
        // blocker is the host, but the trigger's source stays the attachment.
        else if (trigger is EventPattern.BlockEvent &&
            (ability.binding == TriggerBinding.SELF || ability.binding == TriggerBinding.ATTACHED) &&
            trigger.attackerFilter != null &&
            event is com.wingedsheep.engine.core.BlockingRelationshipsEvent) {
            val attackerFilter = trigger.attackerFilter!!
            val blockerId = if (ability.binding == TriggerBinding.ATTACHED) {
                state.getEntity(entityId)
                    ?.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()
                    ?.targetId ?: return true
            } else entityId
            // CR 509.3b: a creature put onto the battlefield blocking never "blocks a creature".
            val blockedAttackerIds = if (blockerId in event.enteredBlockers) emptyList()
                else event.blockers[blockerId] ?: emptyList()
            for (attackerId in blockedAttackerIds) {
                if (predicateEvaluator.matches(
                        state, projected, attackerId, attackerFilter,
                        PredicateContext(controllerId = controllerId, sourceId = entityId)
                    )) {
                    triggers.add(
                        PendingTrigger(
                            ability = ability,
                            sourceId = entityId,
                            sourceName = cardComponent.name,
                            controllerId = controllerId,
                            triggerContext = TriggerContext(triggeringEntityId = attackerId)
                        )
                    )
                }
            }
        }
        // "Whenever this creature becomes blocked[ by ...]" (BecomesBlockedEvent, SELF/ATTACHED).
        // Two shapes that differ in firing count:
        //   - Unfiltered ("becomes blocked"): becoming blocked is a single event no
        //     matter how many creatures block, so fire exactly ONCE with the combat creature as
        //     the triggering entity. This keeps blocker-count payoffs correct (Rampage:
        //     +N/+N for each creature blocking it beyond the first) and avoids prompting
        //     "may" abilities once per blocker (Gustcloak).
        //   - Filtered ("becomes blocked by a creature matching [filter]"): fire once per
        //     matching blocker, with triggeringEntityId = the blocker, so effects targeting
        //     the triggering entity resolve to that blocker (Flanking gives each -1/-1).
        else if (trigger is EventPattern.BecomesBlockedEvent &&
            (ability.binding == TriggerBinding.SELF || ability.binding == TriggerBinding.ATTACHED) &&
            event is com.wingedsheep.engine.core.BlockingRelationshipsEvent) {
            val combatCreatureId = if (ability.binding == TriggerBinding.ATTACHED) {
                state.getEntity(entityId)
                    ?.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()
                    ?.targetId ?: return true
            } else entityId
            val blockerFilter = trigger.filter
            if (blockerFilter == null) {
                val isBlocked = combatCreatureId in event.newlyBlockedAttackers
                if (isBlocked) {
                    triggers.add(
                        PendingTrigger(
                            ability = ability,
                            sourceId = entityId,
                            sourceName = cardComponent.name,
                            controllerId = controllerId,
                            triggerContext = TriggerContext(triggeringEntityId = combatCreatureId)
                        )
                    )
                }
            } else {
                // CR 509.3f: the blocker's characteristics are read as it becomes a
                // blocking creature, i.e. now.
                val matchingBlockers = event.blockers.entries
                    .filter { (blockerId, attackerIds) ->
                        attackerIds.contains(combatCreatureId) && predicateEvaluator.matches(
                            state, projected, blockerId, blockerFilter,
                            PredicateContext(controllerId = controllerId, sourceId = entityId)
                        )
                    }
                    .map { it.key }
                // "by one or more [filter] creatures" (CR 509.3e): one trigger for the
                // whole event, about the blocked creature, capturing every matching blocker.
                val firingBlockers = if (trigger.oncePerCombat) matchingBlockers.take(1) else matchingBlockers
                val capturedBlockers = matchingBlockers.takeIf { trigger.oncePerCombat }
                for (blockerId in firingBlockers) {
                    triggers.add(
                        PendingTrigger(
                            ability = ability,
                            sourceId = entityId,
                            sourceName = cardComponent.name,
                            controllerId = controllerId,
                            triggerContext = TriggerContext(
                                triggeringEntityId = if (trigger.oncePerCombat) combatCreatureId else blockerId,
                                capturedEntityIds = capturedBlockers,
                                capturedObjects = capturedBlockers?.mapNotNull { state.objectRef(it) }
                            )
                        )
                    )
                }
            }
        }
        // Global pair triggers compare both combatants at the moment a block is created.
        // During matching the subject is the reference creature. The resolving ability
        // refers to its partner, even if powers have changed in the meantime.
        else if (trigger is EventPattern.BlocksOrBecomesBlockedByEvent && ability.binding == TriggerBinding.ANY &&
            event is com.wingedsheep.engine.core.BlockingRelationshipsEvent) {
            fun matchPair(subject: EntityId, partner: EntityId) {
                val subjectFilter = trigger.subjectFilter ?: return
                val partnerFilter = trigger.partnerFilter ?: return
                val context = PredicateContext(controllerId = controllerId, sourceId = entityId, triggeringEntityId = subject)
                if (!predicateEvaluator.matches(state, projected, subject, subjectFilter, context) ||
                    !predicateEvaluator.matches(state, projected, partner, partnerFilter, context)) return
                triggers.add(PendingTrigger(
                    ability = ability,
                    sourceId = entityId,
                    sourceName = cardComponent.name,
                    controllerId = controllerId,
                    triggerContext = TriggerContext(triggeringEntityId = partner)
                ))
            }
            for ((blocker, attackers) in event.blockers) {
                for (attacker in attackers) {
                    matchPair(attacker, blocker)
                    if (blocker !in event.enteredBlockers) matchPair(blocker, attacker)
                }
            }
        }
        // For "blocks or becomes blocked by [filter]" (BlocksOrBecomesBlockedByEvent),
        // check both blocking and being-blocked relationships and create one trigger per
        // matching partner. Supports SELF binding (the creature itself) and ATTACHED
        // binding (an Equipment/Aura whose equipped/enchanted creature is in combat —
        // Barrow-Blade); for ATTACHED the combat relationships are read against the
        // attached creature, but the trigger's source stays the equipment.
        else if (trigger is EventPattern.BlocksOrBecomesBlockedByEvent &&
            (ability.binding == TriggerBinding.SELF || ability.binding == TriggerBinding.ATTACHED) &&
            event is com.wingedsheep.engine.core.BlockingRelationshipsEvent) {
            val combatCreatureId: EntityId? = if (ability.binding == TriggerBinding.ATTACHED) {
                state.getEntity(entityId)
                    ?.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()
                    ?.targetId
            } else entityId
            val partners = mutableListOf<EntityId>()

            if (combatCreatureId != null) {
                // Case 1: combat creature is a blocker — partners are the attackers it blocks
                // (none if it was put onto the battlefield blocking — CR 509.4)
                val blockedAttackerIds = event.blockers[combatCreatureId]
                    .takeIf { combatCreatureId !in event.enteredBlockers }
                if (blockedAttackerIds != null) {
                    partners.addAll(blockedAttackerIds)
                }

                // Case 2: combat creature is an attacker — partners are blockers blocking it
                for ((blockerId, attackerIds) in event.blockers) {
                    if (attackerIds.contains(combatCreatureId)) {
                        partners.add(blockerId)
                    }
                }
            }

            val matchingPartners = partners.distinct().filter { partnerId ->
                val partnerFilter = trigger.partnerFilter
                partnerFilter == null || predicateEvaluator.matches(
                    state, projected, partnerId, partnerFilter,
                    PredicateContext(controllerId = controllerId, sourceId = entityId)
                )
            }
            // "…blocks or becomes blocked *by* [filter]" is once per matching partner
            // (Corrosive Ooze). The partner-less wording "…blocks or becomes blocked"
            // is a single trigger however many creatures it is paired with (Spitting
            // Slug), so collapse to the first matching partner — it still binds an "it".
            // The single trigger also captures every matching partner under the
            // trigger's captured collection — "you may exile one of those creatures"
            // (Godsend) chooses among them at resolution, untargeted. A per-partner
            // trigger captures its pair — "destroy both creatures" (Dead-Iron Sledge)
            // names the creature equipped as it triggered, wherever the Equipment is now.
            val firingPartners =
                if (trigger.oncePerCombat) matchingPartners.take(1) else matchingPartners
            for (partnerId in firingPartners) {
                val captured = if (trigger.oncePerCombat) matchingPartners
                    else listOfNotNull(combatCreatureId, partnerId)
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = entityId,
                        sourceName = cardComponent.name,
                        controllerId = controllerId,
                        triggerContext = TriggerContext(
                            triggeringEntityId = partnerId,
                            capturedEntityIds = captured,
                            capturedObjects = captured.mapNotNull { state.objectRef(it) }
                        )
                    )
                )
            }
        }
        // "Whenever a Rogue you control attacks and isn't blocked, it gets +2/+1" (Stinkdrinker
        // Bandit): ANY / OTHER fan out one trigger per matching unblocked attacker (CR 603.2c),
        // that attacker being the triggering entity.
        else if (trigger is EventPattern.BecomesUnblockedEvent &&
            (ability.binding == TriggerBinding.ANY || ability.binding == TriggerBinding.OTHER) &&
            event is com.wingedsheep.engine.core.BlockersDeclaredEvent) {
            for (attackerId in matcher.unblockedAttackersMatching(
                trigger, ability.binding, event, entityId, controllerId, state
            )) {
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = entityId,
                        sourceName = cardComponent.name,
                        controllerId = controllerId,
                        triggerContext = TriggerContext(triggeringEntityId = attackerId)
                    )
                )
            }
        }
        // "Whenever enchanted/equipped creature attacks and isn't blocked"
        // (Farrel's Mantle). BecomesUnblockedEvent piggybacks on BlockersDeclaredEvent
        // and its condition is a *negative* over the whole block map — "no blocker
        // lists this attacker" — which the per-entity AttachmentTriggerDetector path
        // cannot express, so ATTACHED is resolved here alongside the sibling
        // BlocksOrBecomesBlockedBy case. The combat relationships are read against the
        // enchanted creature; the trigger's source stays the Aura/Equipment, and the
        // triggering entity is the attacker so "it"/"its controller" bind to it.
        else if (trigger is EventPattern.BecomesUnblockedEvent &&
            ability.binding == TriggerBinding.ATTACHED &&
            event is com.wingedsheep.engine.core.BlockersDeclaredEvent) {
            val attachedCreatureId = state.getEntity(entityId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()
                ?.targetId
            if (attachedCreatureId != null && matcher.isUnblockedBy(event, attachedCreatureId, state)) {
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = entityId,
                        sourceName = cardComponent.name,
                        controllerId = controllerId,
                        triggerContext = TriggerContext(triggeringEntityId = attachedCreatureId)
                    )
                )
            }
        }
        else return false
        return true
    }

    private fun addNonCombatTriggers(
        state: GameState,
        projected: ProjectedState,
        event: EngineGameEvent,
        entry: TriggerIndex.IndexedEntity,
        ability: TriggeredAbility,
        trigger: EventPattern,
        samePlayerDrawsLaterInBatch: Int,
        triggers: MutableList<PendingTrigger>,
    ) {
        val entityId = entry.entityId
        val cardComponent = entry.cardComponent
        val controllerId = entry.controllerId
        // "Whenever one or more creatures an opponent controls attack you and aren't
        // blocked, that player …" (Coveted Jewel). The block event names no attacking
        // player, so bind the unblocked attackers' controller as the triggering player —
        // once per such player when several attack together (2HG; the card's ruling).
        if (trigger is EventPattern.CreaturesAttackYouEvent &&
            trigger.unblocked) {
            val attackers = matcher.unblockedAttackersAgainstYou(
                trigger, event, controllerId, state
            )
            for ((attackingPlayer, theirs) in attackers.groupBy { projected.getController(it) }) {
                if (attackingPlayer == null) continue
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = entityId,
                        sourceName = cardComponent.name,
                        controllerId = controllerId,
                        triggerContext = TriggerContext(
                            triggeringPlayerId = attackingPlayer,
                            capturedEntityIds = theirs
                        )
                    )
                )
            }
        }
        // "Whenever an opponent attacks a planeswalker you control with one or more
        // creatures, … that player" (Oath of Kaya): once per attacked planeswalker (the
        // card's ruling), the attacking player bound by fromEvent as "that player", the
        // planeswalker as the triggering entity, its attackers as the captured collection.
        else if (trigger is EventPattern.CreaturesAttackYouEvent &&
            trigger.defenders ==
            AttackedDefenders.EACH_PLANESWALKER_YOU_CONTROL &&
            event is AttackersDeclaredEvent) {
            val attacked = matcher.attackedPlaneswalkersYouControl(
                trigger, event, controllerId, state
            )
            for ((planeswalkerId, attackers) in attacked) {
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = entityId,
                        sourceName = cardComponent.name,
                        controllerId = controllerId,
                        triggerContext = TriggerContext.fromEvent(event).copy(
                            triggeringEntityId = planeswalkerId,
                            capturedEntityIds = attackers
                        )
                    )
                )
            }
        }
        // "Whenever a player attacks you with one or more creatures, that player gets
        // twice that many rad counters" (Struggle for Project Purity): capture the
        // attackers declared at you, so "that many" is fixed at declaration (CR 508.1)
        // rather than re-counted at resolution after removals from combat.
        else if (trigger is EventPattern.CreaturesAttackYouEvent &&
            event is AttackersDeclaredEvent) {
            triggers.add(
                PendingTrigger(
                    ability = ability,
                    sourceId = entityId,
                    sourceName = cardComponent.name,
                    controllerId = controllerId,
                    triggerContext = TriggerContext.fromEvent(event).copy(
                        capturedEntityIds = matcher.attackersAgainstYou(
                            trigger, event, entityId, controllerId, state
                        )
                    )
                )
            )
        }
        // "Whenever you attack a player" (CR 508.3e) fires once for each player
        // attacked, binding that player as "that player" (Echoing Assault, Meriadoc
        // Brandybuck — the cards' rulings).
        else if (trigger is EventPattern.YouAttackEvent &&
            trigger.attackedPlayer != null &&
            event is AttackersDeclaredEvent) {
            val attacked = matcher.attackedPlayersFor(
                trigger, event, entityId, controllerId, state
            )
            for ((defender, attackers) in attacked) {
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = entityId,
                        sourceName = cardComponent.name,
                        controllerId = controllerId,
                        triggerContext = TriggerContext.fromEvent(event).copy(
                            triggeringPlayerId = if (defender in state.turnOrder) defender
                                else state.projectedState.getController(defender),
                            capturedEntityIds = attackers,
                            capturedAttackerDefenders = attackers.associateWith { defender },
                        )
                    )
                )
            }
        }
        // For "whenever [a player] draws a card" (DrawEvent), drawing N cards via a
        // single effect creates N separate trigger firings — one per card drawn
        // (CR 121.2 + 603.2). The engine emits a single aggregate CardsDrawnEvent, so
        // expand it here. `firstInDrawStep` singles out the first card of the drawer's
        // draw step (CR 504.1) to skip (Orcish Bowmasters) or keep alone (Wiretapping)
        // — the matcher computes the final firing count.
        else if (trigger is EventPattern.DrawEvent && event is CardsDrawnEvent) {
            val firings = matcher.drawTriggerFiringCount(
                trigger, event, controllerId, state,
                samePlayerDrawsLaterInBatch
            )
            repeat(firings) {
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = entityId,
                        sourceName = cardComponent.name,
                        controllerId = controllerId,
                        triggerContext = TriggerContext.fromEvent(event)
                    )
                )
            }
        }
        // Same shape for "whenever an opponent discards a card" — discarding N cards
        // through one effect creates N separate trigger firings, one per matching card,
        // and each firing binds *its* card as the triggering entity so "exile it from
        // their graveyard" (Tinybones, Bauble Burglar) acts on the right card (CR 400.7e
        // — the trigger can find the object the discarded card became in the graveyard).
        // Batch wording ("whenever you discard one or more cards", CR 603.2c) collapses
        // the whole event to a single firing — CardsDiscardedEvent is already one event
        // per discard action, so the cap is exactly the printed once-per-event — and has
        // no single "it" to bind; it carries the matching cards as its captured collection.
        // A mill trigger fires once per matching milled card, or once per mill
        // instruction for "one or more" (batch) — see TriggerMatcher.millTriggerContexts.
        else if (trigger is EventPattern.MillEvent &&
            event is com.wingedsheep.engine.core.CardsMilledEvent) {
            for (millContext in matcher.millTriggerContexts(
                trigger as EventPattern.MillEvent, event, entityId, controllerId, state
            )) {
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = entityId,
                        sourceName = cardComponent.name,
                        controllerId = controllerId,
                        triggerContext = millContext
                    )
                )
            }
        }
        else if (trigger is EventPattern.DiscardEvent &&
            event is CardsDiscardedEvent) {
            val discardTrigger = trigger as EventPattern.DiscardEvent
            val matchingCards = matcher.matchingDiscardedCards(
                discardTrigger,
                event,
                entityId,
                controllerId,
                state
            )
            val boundCards: List<EntityId?> = if (discardTrigger.batch) {
                if (matchingCards.isEmpty()) emptyList() else listOf(null)
            } else {
                matchingCards
            }
            for (discardedCardId in boundCards) {
                // A batch firing carries the matching discarded cards as its captured
                // collection — the "them" of "exile them from your graveyard" (Toluz,
                // Clever Conductor).
                val context = TriggerContext.fromEvent(event).let {
                    if (discardTrigger.batch) it.copy(capturedEntityIds = matchingCards)
                    else it.copy(triggeringEntityId = discardedCardId)
                }
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = entityId,
                        sourceName = cardComponent.name,
                        controllerId = controllerId,
                        triggerContext = context
                    )
                )
            }
        } else {
            // For abilities like Death Match where the triggered ability should be
            // controlled by the triggering entity's controller, not the source's controller
            val effectiveControllerId = if (ability.controlledByTriggeringEntityController) {
                val triggeringEntityId = TriggerContext.fromEvent(event).triggeringEntityId
                if (triggeringEntityId != null) {
                    (event as? ZoneChangeEvent)?.lastKnown?.controllerId
                        ?: projected.getController(triggeringEntityId) ?: controllerId
                } else {
                    controllerId
                }
            } else {
                controllerId
            }

            // Lock in the attached creature's power for Aura/Equipment abilities that
            // read "enchanted/equipped creature ... its power" (e.g. Pain for All). The
            // creature — and the aura — may leave before the ability resolves (removed in
            // response to the aura's ETB trigger), in which case the resolver falls back to
            // this last-known value (CR 608.2h).
            val enchantedPower = state.getEntity(entityId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()
                ?.targetId
                ?.let { projected.getPower(it) }

            // "Whenever you cast a spell that targets one or more [filter], **those**
            // …" — capture the matching targets now, at trigger time. The triggered
            // ability exists on the stack independently of the spell that caused it
            // (CR 113.7a), and the spell sits *under* it, so an opponent can counter or
            // retarget it in response: a payoff that re-read the spell's live
            // TargetsComponent at resolution would silently act on nothing, or on the
            // wrong creature. Seeded into the resolving ability's pipeline as
            // TRIGGER_CAPTURED_COLLECTION, the same channel batch ETB triggers use.
            val capturedTargets = (event as? SpellCastEvent)?.let {
                matcher.capturedCastTargets(trigger, it, state, entityId, controllerId)
            }
            triggers.add(
                PendingTrigger(
                    ability = ability,
                    sourceId = entityId,
                    sourceName = cardComponent.name,
                    carriedPipeline = (event as? com.wingedsheep.engine.core.VotingFinishedEvent)?.let { vote ->
                        val mine = vote.ballots.filter { it.playerId == controllerId }.map { it.choice }.toSet()
                        val opponents = vote.ballots.filter { state.areOpponents(controllerId, it.playerId) }
                        val (same, different) = opponents.partition { it.choice in mine }
                        com.wingedsheep.engine.handlers.PipelineState(storedCollections = mapOf(
                            com.wingedsheep.sdk.scripting.effects.IterationSpace.VOTED_TOGETHER to same.map { it.playerId }.distinct(),
                            com.wingedsheep.sdk.scripting.effects.IterationSpace.VOTED_DIFFERENTLY to different.map { it.playerId }.distinct()
                        ))
                    },
                    controllerId = effectiveControllerId,
                    triggerContext = TriggerContext.fromEvent(event).let { ctx ->
                        ctx.copy(
                            enchantedCreatureLastKnownPower = enchantedPower,
                            // Never clobber a capture the event itself carries
                            // (manifest dread's graveyard cards).
                            capturedEntityIds = capturedTargets ?: ctx.capturedEntityIds,
                            capturedEntitySnapshots = capturedTargets?.let { copiableSnapshots(state, it) }
                        ).withYouAttackAttackers(trigger, event, entityId, controllerId, state)
                    }
                )
            )
        }
    }

    /**
     * Whether the card [sourceId], now outside the battlefield, was already the object it is before
     * [departure] happened (CR 603.10a). Every zone change numbers the new object from one counter,
     * and a departure knows where that counter stood when its simultaneous event began.
     */
    private fun wasHereBefore(state: GameState, sourceId: EntityId, departure: ZoneChangeEvent): Boolean {
        val eventStart = departure.lastKnown?.lookBackGrants?.event ?: departure.newObject?.generation ?: return true
        val arrival = state.objectIdentities[sourceId]?.generation ?: return true
        return arrival < eventStart
    }

    /**
     * The abilities of permanents that were on the battlefield as [event] put something there (the
     * entrant's own among them) or ended a vote, and have left it since. See [DepartedEntryObservers].
     */
    private fun detectDepartedObservers(
        state: GameState,
        eventIndex: Int,
        event: EngineGameEvent,
        departed: DepartedEntryObservers,
        index: TriggerIndex,
    ): List<PendingTrigger> {
        val entry = (event as? ZoneChangeEvent)?.takeIf { it.toZone == Zone.BATTLEFIELD }
        val visits = when {
            entry != null -> departed.visits
            event is com.wingedsheep.engine.core.VotingFinishedEvent -> departed.voteVisits
            else -> return emptyList()
        }
        if (visits.isEmpty()) return emptyList()
        val triggers = mutableListOf<PendingTrigger>()
        for (visit in visits) {
            if (!visit.saw(eventIndex, event)) continue
            val observer = (if (entry != null) visit.observer(state, index, listOf(entry), abilityResolver, cardRegistry)
                else visit.observer(state, index, emptyList(), abilityResolver, cardRegistry) { it == EventPattern.VotingFinished })
                ?: continue
            for (ability in observer.abilities) {
                if (matcher.matchesTrigger(ability.trigger, ability.binding, event, observer.entityId, observer.controllerId, state)) {
                    val firstNew = triggers.size
                    addMatchedTriggers(state, state.projectedState, event, observer, ability, 0, triggers)
                    for (i in firstNew until triggers.size) triggers[i] = triggers[i].fromDeparted(visit)
                }
            }
        }
        return triggers
    }

    /** This trigger with its source as it was on [visit]: it left before the ability could be told of it (CR 608.2h). */
    private fun PendingTrigger.fromDeparted(visit: DepartedEntryObservers.Visit): PendingTrigger = copy(
        sourceBattlefieldTimestamp = visit.departure.lastKnown?.battlefieldEntryTimestamp,
        lastKnownSourceSnapshot = visit.departure.lastKnown,
    )

    private fun detectTriggersForEvent(
        state: GameState,
        event: EngineGameEvent,
        index: TriggerIndex,
        samePlayerDrawsLaterInBatch: Int = 0,
        battlefieldDepartures: Map<EntityId, ZoneChangeEvent> = emptyMap(),
        indexBefore: TriggerIndex = index,
        damageSourceHadLeft: Boolean = false,
    ): List<PendingTrigger> {
        val triggers = mutableListOf<PendingTrigger>()
        val projected = state.projectedState

        // Check only battlefield permanents with triggers relevant to this event type
        val entries = entriesAsOf(state, event, index.getEntitiesForEvent(event))
        for (entry in entries) {
            val entityId = entry.entityId
            val cardComponent = entry.cardComponent
            val controllerId = entry.controllerId
            // A permanent that left and returned within this batch (a flicker) is on the battlefield
            // again as a new object (CR 400.7) that never saw its old self leave. That departure's
            // look-back triggers belong to [DeathAndLeaveTriggerDetector]; firing here as well would
            // trigger "whenever this or another creature leaves" twice for one departure.
            if (event is ZoneChangeEvent && event.isBattlefieldDeparture &&
                event.toZone != Zone.BATTLEFIELD && event.entityId == entityId) continue

            for (ability in entry.abilities) {
                if (Zone.BATTLEFIELD !in ability.activeZones) continue
                if (isGraveyardToHandSelfTrigger(ability, event, entityId)) continue
                if (matcher.matchesTrigger(ability.trigger, ability.binding, event, entityId, controllerId, state)) {
                    addMatchedTriggers(state, projected, event, entry, ability, samePlayerDrawsLaterInBatch, triggers)
                }
            }
        }

        // Check the non-battlefield zones a card's abilities can function from for non-step triggers
        // (CR 113.6b). Graveyard: Dragon Shadow's "when a creature with MV 6+ enters, return this
        // from graveyard". Command zone: an *eminence* cast trigger — Edgar Markov's "whenever you
        // cast another Vampire spell" has to fire while Edgar sits in the command zone, which no
        // battlefield scan reaches.
        //
        // Exile: a suspended card's "when the last time counter is removed from this card" (Riftmarked
        // Knight), suspend's own cast trigger, and abilities an exiled card was granted (Uvilda, Dean of
        // Perfection). Madness is synthesized by its own detector and is never among these abilities.
        for ((entityId, cardComponent, ownerId, abilities) in index.outsideBattlefield) {
            for (ability in abilities) {
                // Explicit battlefield-exit triggers use the dedicated look-back detectors.
                // "From anywhere" triggers instead see the card in its destination zone,
                // including abilities restored when it leaves the battlefield.
                if (event is ZoneChangeEvent && event.isBattlefieldDeparture &&
                    event.entityId == entityId &&
                    matcher.battlefieldExitAtoms(ability.trigger).isNotEmpty()
                ) continue
                // Nor does one see a permanent that left before its own source got here, or with it:
                // Boneyard Scourge dying alongside another Dragon (ruling 2017-08-25), or Krovikan Rot,
                // put into the graveyard only after it destroyed the creature.
                if (event is ZoneChangeEvent && event.isBattlefieldDeparture &&
                    matcher.battlefieldExitAtoms(ability.trigger).isNotEmpty() &&
                    !wasHereBefore(state, entityId, event)
                ) continue
                // One watching *another* permanent leave (Nether Traitor) looks back too: it doesn't
                // trigger if a Yixlid Jailer leaving alongside had already taken the ability.
                if (indexBefore !== index && event is ZoneChangeEvent && event.isBattlefieldDeparture &&
                    matcher.battlefieldExitAtoms(ability.trigger).isNotEmpty() &&
                    indexBefore.outsideBattlefield.none { it.entityId == entityId && ability in it.abilities }
                ) continue
                if (isGraveyardToHandSelfTrigger(ability, event, entityId)) continue
                val millTrigger = ability.trigger as? EventPattern.MillEvent
                if (millTrigger != null && event is com.wingedsheep.engine.core.CardsMilledEvent) {
                    for (millContext in matcher.millTriggerContexts(millTrigger, event, entityId, ownerId, state)) {
                        triggers.add(PendingTrigger(ability = ability, sourceId = entityId, sourceName = cardComponent.name,
                            controllerId = ownerId, triggerContext = millContext))
                    }
                    continue
                }
                if (matcher.matchesTrigger(ability.trigger, ability.binding, event, entityId, ownerId, state)) {
                    // "Whenever your commander attacks" (or "a [filter] attacks and isn't
                    // blocked") from the graveyard fans out per matching attacker exactly as
                    // the battlefield scan does (CR 603.2c); the bare matcher only checks
                    // that someone matched.
                    val atom = matcher.matchedAtom(ability.trigger, ability.binding, event, entityId, ownerId, state)
                    val fanOut = matcher.perAttackerFanOut(atom, ability.binding, event, entityId, ownerId, state)
                    if (fanOut != null) {
                        for (attackerId in fanOut) {
                            triggers.add(PendingTrigger(ability = ability, sourceId = entityId, sourceName = cardComponent.name,
                                controllerId = ownerId, triggerContext = TriggerContext(triggeringEntityId = attackerId)))
                        }
                        continue
                    }
                    // Same trigger-time capture as the battlefield scan above, so a
                    // "…targets one or more X, those X …" ability active from the
                    // graveyard or command zone reads the same snapshot.
                    val capturedTargets = (event as? SpellCastEvent)?.let {
                        matcher.capturedCastTargets(ability.trigger, it, state, entityId, ownerId)
                    }
                    triggers.add(
                        PendingTrigger(
                            ability = ability,
                            sourceId = entityId,
                            sourceName = cardComponent.name,
                            controllerId = ownerId,
                            triggerContext = TriggerContext.fromEvent(event).let { ctx ->
                                if (capturedTargets == null) ctx.withAttackersAgainstYou(ability.trigger, event, entityId, ownerId, state)
                                else ctx.copy(
                                    capturedEntityIds = capturedTargets,
                                    capturedEntitySnapshots = copiableSnapshots(state, capturedTargets)
                                )
                            }
                        )
                    )
                }
            }
        }

        // Check global granted triggered abilities (e.g., False Cure)
        detectGlobalGrantedTriggers(state, event, triggers)

        // The inherent speed trigger every player with speed has (CR 702.179d)
        detectInherentSpeedTriggers(state, event, triggers)

        // Handle death triggers (source might not be on battlefield anymore)
        if (event is ZoneChangeEvent && event.toZone == Zone.GRAVEYARD &&
            event.isBattlefieldDeparture) {
            deathAndLeaveDetector.detectDeathTriggers(state, index.statics, event, triggers)
            // Handle "whenever a creature dealt damage by this creature this turn dies" triggers
            deathAndLeaveDetector.detectCreatureDealtDamageBySourceDiesTriggers(state, event, triggers, projected, index)
            // Handle persist (CR 702.79) — nontoken creature with persist dies with no -1/-1 counter
            deathAndLeaveDetector.detectPersistTriggers(state, event, triggers)
            // Handle undying (CR 702.93) — permanent with undying dies with no +1/+1 counter
            deathAndLeaveDetector.detectUndyingTriggers(state, event, triggers)
            // Handle Enduring (Duskmourn Glimmer cycle) — nontoken creature with Enduring dies and
            // returns as an enchantment.
            deathAndLeaveDetector.detectEnduringTriggers(state, event, triggers)
        }

        // Handle leaves-the-battlefield triggers (source is no longer on battlefield)
        if (event is ZoneChangeEvent && event.isBattlefieldDeparture) {
            deathAndLeaveDetector.detectLeavesBattlefieldTriggers(state, index.statics, event, triggers)
            // ATTACHED zone-change triggers on auras that left with their creature, to any zone —
            // after it in an SBA, or alongside it (Farewell exiling both, CR 603.10a). Detected on
            // the AURA's zone change event using lastKnownAttachedTo.
            deathAndLeaveDetector.detectDeadAuraAttachmentTriggers(
                state, index.statics, event, triggers, battlefieldDepartures)
        }

        // A card returning to hand is absent from the graveyard's resident-source pass.
        if (event is ZoneChangeEvent && event.fromZone == Zone.GRAVEYARD && event.toZone == Zone.HAND) {
            detectGraveyardToHandTriggers(state, index.statics, event, triggers)
        }

        // Handle cycling triggers on the cycled card itself (e.g., Renewed Faith)
        if (event is CardCycledEvent) {
            detectCyclingCardTriggers(state, index.statics, event, triggers)
        }

        // Handle "when you discard this card" triggers on the discarded card itself, which now
        // sits in the graveyard (or in exile, if it also had madness) rather than in hand —
        // e.g. Edgar's Awakening. Mirrors the cycling pass above.
        if (event is CardsDiscardedEvent) {
            detectSelfDiscardTriggers(state, index.statics, event, triggers)
        }

        // Handle "when this card becomes plotted" triggers on the plotted card itself, which
        // now sits face up in exile rather than on the battlefield (e.g., Aloe Alchemist).
        if (event is CardPlottedEvent) {
            detectPlottedCardTriggers(state, index.statics, event, triggers)
        }

        // Handle the madness cast offer (CR 702.35a) on a card just discarded into exile.
        if (event is CardExiledWithMadnessEvent) {
            detectMadnessCastTriggers(state, event, triggers)
        }

        // Handle the miracle cast offer (CR 702.94a) on a card just revealed from hand as drawn.
        if (event is CardRevealedForMiracleEvent) {
            detectMiracleCastTriggers(state, event, triggers)
        }

        // Handle damage-received triggers for creatures no longer on the battlefield
        // (e.g., Broodhatch Nantuko dies from combat damage but trigger still fires)
        if (event is DamageDealtEvent && event.targetId !in state.getBattlefield()) {
            damageDetector.detectDamageReceivedTriggers(
                state, index.statics, event, triggers, battlefieldDepartures[event.targetId]
            )
        }

        // Handle damage-source triggers
        if (event is DamageDealtEvent && event.sourceId != null && !damageSourceHadLeft) {
            damageDetector.detectDamageSourceTriggers(
                state, index.statics, event, triggers, projected, battlefieldDepartures[event.sourceId]
            )
        }

        // Handle "whenever a creature/spell deals damage to this" triggers (e.g., Tephraderm)
        if (event is DamageDealtEvent && event.sourceId != null) {
            damageDetector.detectDamagedBySourceTriggers(
                state, index.statics, event, triggers, battlefieldDepartures[event.targetId]
            )
        }

        // Handle "whenever a creature deals damage to you" triggers (e.g., Aurification)
        if (event is DamageDealtEvent && event.sourceId != null && event.targetId in state.turnOrder) {
            damageDetector.detectDamageToControllerTriggers(state, event, triggers, projected, index)
        }

        // Handle general damage observer triggers (e.g., Kazarov: "whenever a creature an opponent controls is dealt damage")
        if (event is DamageDealtEvent) {
            damageDetector.detectDamageObserverTriggers(state, event, triggers, index)
        }

        // The monarch's inherent combat-damage steal (CR 725.2) — a sourceless damage observer
        if (event is DamageDealtEvent && state.monarch != null) {
            damageDetector.detectMonarchStealTrigger(state, event, triggers)
        }

        // Handle "whenever a [subtype] deals combat damage to a player" triggers (e.g., Cabal Slaver)
        if (event is DamageDealtEvent && event.sourceId != null && event.isCombatDamage && event.targetId in state.turnOrder) {
            damageDetector.detectSubtypeDamageToPlayerTriggers(state, event, triggers, index)
        }

        // Handle all ATTACHED-bound triggers on auras/equipment (e.g., Frozen Solid, One with Nature,
        // Guilty Conscience, Extra Arms, Heart-Piercer Bow, Fatal Mutation, Uncontrolled Infestation)
        attachmentDetector.detectAttachmentTriggers(state, event, triggers, index, battlefieldDepartures) { live ->
            if (event is BecomesTargetEvent) entriesAsOf(state, event, live, liveOnly = true) else live
        }

        // Handle "when you gain control of this from another player" triggers (e.g., Risky Move)
        // and "whenever an opponent gains control of a permanent from you" triggers (e.g., Zidane).
        // A stolen *spell* (Invert Polarity) is not a permanent, so neither pass sees it.
        if (event is ControlChangedEvent && !state.isSpellOnStack(event.permanentId)) {
            detectControlChangeTriggers(state, index.statics, event, triggers)
            detectOpponentGainsControlTriggers(state, index.statics, event, triggers)
        }

        // Handle "when you cast this spell" cast triggers on the spell currently being cast
        // (e.g. Sage of the Skies). The spell is on the stack, not the battlefield, so the main
        // index scan above skips it.
        if (event is SpellCastEvent) {
            detectSelfCastTriggers(state, index.statics, event, triggers)
        }

        // Handle an exploit watcher borne by the creature the exploit just sacrificed (CR 603.10a
        // look-back). That creature is in the graveyard by the time the ExploitedEvent fires, so the
        // battlefield index scan above misses its "whenever a creature you control exploits ..."
        // trigger — Skull Skaab exploiting itself, or Colonel Autumn sacrificed to its own or another
        // creature's exploit.
        if (event is com.wingedsheep.engine.core.ExploitedEvent) {
            detectExploitedSacrificedWatcherTriggers(
                state, index.statics, event, triggers, battlefieldDepartures[event.sacrificedId])
        }

        // Handle a "becomes unattached" trigger borne by an attachment that unattached *because* it
        // left the battlefield — it is in the graveyard/exile by now, so the battlefield index scan
        // above can't see it.
        if (event is com.wingedsheep.engine.core.PermanentUnattachedEvent) {
            detectUnattachedAfterLeavingTriggers(
                state, index.statics, event, triggers, battlefieldDepartures[event.attachmentId])
        }

        return triggers
    }

    /**
     * Detect a [EventPattern.BecomesUnattachedEvent] trigger on an attachment that is no longer on
     * the battlefield — it became unattached precisely *because* it left (destroyed, bounced,
     * exiled), which is one of the paths the card asks for.
     *
     * CR 603.6e / 603.10: the ability triggers based on the game state before the event, so an
     * Equipment destroyed while equipping something still sees its own unattach. Stitcher's Graft is
     * the card that needs it — destroying the Graft is how the equipped creature dies.
     *
     * Guarded on the attachment having actually left, so this never double-fires with the index scan
     * that covers the three unattaches where the attachment stays on the battlefield (an explicit
     * unattach effect, re-equipping elsewhere, and the CR 704.5n state-based unattach).
     */
    private fun detectUnattachedAfterLeavingTriggers(
        state: GameState,
        statics: BattlefieldStaticsIndex,
        event: com.wingedsheep.engine.core.PermanentUnattachedEvent,
        triggers: MutableList<PendingTrigger>,
        departure: ZoneChangeEvent?,
    ) {
        val attachmentId = event.attachmentId
        if (attachmentId in state.getBattlefield()) return

        val container = state.getEntity(attachmentId) ?: return
        val cardComponent = container.get<CardComponent>() ?: return

        val abilities = departedAbilities(state, statics, attachmentId, departure, cardComponent.cardDefinitionId)
        for (ability in abilities) {
            if (ability.trigger !is EventPattern.BecomesUnattachedEvent) continue
            // The ability functioned from the battlefield right up to the moment it left; a
            // graveyard/exile-active ability is a different thing entirely.
            if (Zone.BATTLEFIELD !in ability.activeZones) continue
            if (!matcher.matchesTrigger(
                    ability.trigger, ability.binding, event, attachmentId, event.controllerId, state
                )
            ) continue
            triggers.add(
                PendingTrigger(
                    ability = ability,
                    sourceId = attachmentId,
                    sourceName = cardComponent.name,
                    controllerId = event.controllerId,
                    triggerContext = TriggerContext.fromEvent(event)
                )
            )
        }
    }

    /**
     * Detect an exploit watcher borne by the creature an exploit ability just sacrificed, which is no
     * longer on the battlefield when its [com.wingedsheep.engine.core.ExploitedEvent] fires.
     *
     * CR 603.10a: abilities that trigger when a player sacrifices a permanent "look back in time" — the
     * game uses the appearance of objects immediately before the sacrifice. "Exploits a creature" *is* that
     * sacrifice (CR 702.110b), so the creature being sacrificed still sees it: a self-exploiting Skull Skaab
     * fires its own watcher (the DTK Silumgar Butcher ruling), and so does Colonel Autumn whether it
     * exploits itself or is sacrificed to another creature's exploit.
     *
     * The look-back covers only the sacrificed object. A watcher that left the battlefield *before* the
     * exploit resolved (Colonel Autumn bounced in response to its own exploit trigger) was not there
     * immediately before the sacrifice and does not trigger — the Colonel Autumn ruling — even though it
     * is still the event's exploiter.
     *
     * Guards:
     *  - Fires only when the sacrificed creature has actually left the battlefield, so this never
     *    double-fires with the battlefield index scan.
     *  - [TriggerBinding.SELF] / [TriggerBinding.OTHER] are still checked against the exploiter by the
     *    matcher: a sacrificed SELF watcher fires only for its own exploit, an OTHER watcher only for
     *    another creature's.
     */
    private fun detectExploitedSacrificedWatcherTriggers(
        state: GameState,
        statics: BattlefieldStaticsIndex,
        event: com.wingedsheep.engine.core.ExploitedEvent,
        triggers: MutableList<PendingTrigger>,
        departure: ZoneChangeEvent?,
    ) {
        val watcherId = event.sacrificedId
        // Still on the battlefield → already covered by the main index scan; avoid a double fire.
        if (watcherId in state.getBattlefield()) return

        val container = state.getEntity(watcherId) ?: return
        val cardComponent = container.get<CardComponent>() ?: return
        // Exploit sacrifices a creature its controller controls (CR 701.21a), so the sacrificed
        // watcher's controller is the exploiter's.
        val controllerId = event.exploiterControllerId

        val abilities = departedAbilities(state, statics, watcherId, departure, cardComponent.cardDefinitionId)
        for (ability in abilities) {
            if (ability.trigger !is EventPattern.ExploitedEvent) continue
            if (!matcher.matchesTrigger(ability.trigger, ability.binding, event, watcherId, controllerId, state)) continue
            triggers.add(
                PendingTrigger(
                    ability = ability,
                    sourceId = watcherId,
                    sourceName = cardComponent.name,
                    controllerId = controllerId,
                    triggerContext = TriggerContext.fromEvent(event)
                )
            )
        }
    }

    /**
     * Detect self-cast triggers on the spell currently being cast — a "when you cast this spell"
     * cast trigger ([EventPattern.CastThisSpellEvent], Sage of the Skies). These are never indexed
     * against battlefield permanents, so this is the only path that fires them.
     *
     * A permanent card's *other* triggered abilities — including [EventPattern.NthSpellCastEvent]
     * ("whenever a player casts their second spell each turn") — function only on the battlefield
     * (CR 113.6), so a Hearthborn Battler or Plan for All Outcomes that is itself the Nth spell
     * cast does **not** trigger off its own cast.
     */
    /** Each optional additional cost [cardDefinitionId] offers, mapped to whether [declared] says it was paid. */
    private fun optionalCostChoices(
        cardDefinitionId: String,
        declared: (ChoiceSlot) -> Boolean
    ): Map<ChoiceSlot, Boolean> =
        cardRegistry.getCard(cardDefinitionId)?.keywordAbilities
            ?.filterIsInstance<KeywordAbility.OptionalAdditionalCost>()
            ?.associate { it.declaredSlot to declared(it.declaredSlot) }
            ?: emptyMap()

    private fun detectSelfCastTriggers(
        state: GameState,
        statics: BattlefieldStaticsIndex,
        event: SpellCastEvent,
        triggers: MutableList<PendingTrigger>
    ) {
        val entityId = event.spellEntityId
        val container = state.getEntity(entityId) ?: return
        val cardComponent = container.get<CardComponent>() ?: return
        if (container.isFaceDownObject) return

        val abilities = abilityResolver.getTriggeredAbilities(entityId, cardComponent.cardDefinitionId, state, statics)
        val controllerId = event.casterId

        val castManaSpent by lazy { com.wingedsheep.engine.handlers.ManaSpentReader.snapshot(state, entityId) }
        val castCostChoices by lazy {
            optionalCostChoices(cardComponent.cardDefinitionId) { it == event.declaredCostSlot } +
                listOfNotNull(event.declaredCostSlot?.let { it to true }).toMap()
        }
        for (ability in abilities) {
            if (ability.trigger !is EventPattern.CastThisSpellEvent) continue
            if (matcher.matchesTrigger(ability.trigger, ability.binding, event, entityId, controllerId, state)) {
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = entityId,
                        sourceName = cardComponent.name,
                        controllerId = controllerId,
                        triggerContext = TriggerContext.fromEvent(event).copy(
                            selfCastCostChoices = castCostChoices,
                            selfCastAdditionalCostChoices = container.get<com.wingedsheep.engine.state.components.stack.SpellOnStackComponent>()
                                ?.additionalCostChoices ?: emptyMap(),
                            selfCastManaSpent = castManaSpent
                        )
                    )
                )
            }
        }
    }

    /**
     * Attack-declaration triggers detected off the battlefield scan (delayed, graveyard/command
     * zone, global grants) capture their attackers the way the battlefield path does, so "that
     * many" reads the declared attackers there too — the defender side "…attack you"
     * ([TriggerMatcher.attackersAgainstYou]) and the attacker side ([withYouAttackAttackers]).
     */
    private fun TriggerContext.withAttackersAgainstYou(
        trigger: EventPattern,
        event: EngineGameEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState
    ): TriggerContext {
        val attackTrigger = trigger as? EventPattern.CreaturesAttackYouEvent
            ?: return withYouAttackAttackers(trigger, event, sourceId, controllerId, state)
        return copy(capturedEntityIds = matcher.attackersAgainstYou(attackTrigger, event, sourceId, controllerId, state))
    }

    /**
     * "Whenever you attack with one or more creatures, create that many …" (Rabble Rousing) and its
     * delayed / emblem forms ("whenever one or more nontoken creatures attack this turn, create that
     * many …" — Basri Ket's −2): freeze the declared attackers the trigger counted as its captured
     * collection, and whom each was declared attacking, so "that many" and "those creatures" read
     * the declaration even after an attacker leaves combat. The per-attacked-player form
     * ([EventPattern.YouAttackEvent.attackedPlayer]) binds a player and captures the attackers per defender separately.
     */
    private fun TriggerContext.withYouAttackAttackers(
        trigger: EventPattern,
        event: EngineGameEvent,
        sourceId: EntityId,
        controllerId: EntityId,
        state: GameState
    ): TriggerContext {
        val attackTrigger = trigger as? EventPattern.YouAttackEvent ?: return this
        if (attackTrigger.attackedPlayer != null || event !is AttackersDeclaredEvent) return this
        val attackers = matcher.youAttackAttackers(attackTrigger, event, sourceId, controllerId, state)
        return copy(
            capturedEntityIds = attackers,
            capturedAttackerDefenders = attackers.mapNotNull { id ->
                state.getEntity(id)
                    ?.get<com.wingedsheep.engine.state.components.combat.AttackingComponent>()
                    ?.defenderId?.let { id to it }
            }.toMap()
        )
    }

    /**
     * Detect triggers from global granted triggered abilities (e.g., False Cure).
     * These are triggered abilities not attached to any permanent, created by
     * spell effects and stored in GameState.globalGrantedTriggeredAbilities.
     */
    private fun detectGlobalGrantedTriggers(
        state: GameState,
        event: EngineGameEvent,
        triggers: MutableList<PendingTrigger>
    ) {
        if (state.globalGrantedTriggeredAbilities.isEmpty()) return

        for (global in state.globalGrantedTriggeredAbilities) {
            val ability = global.ability
            // Use a dummy sourceId for matchesTrigger (global abilities aren't attached to entities)
            if (matcher.matchesTrigger(ability.trigger, ability.binding, event, global.sourceId, global.controllerId, state)) {
                // "Whenever a creature attacks you" on an emblem (Garruk, Apex Predator) fans out per
                // matching attacker exactly as the battlefield and graveyard scans do (CR 603.2c),
                // binding each attacker as the triggering entity; the bare matcher only checks that
                // someone matching attacked.
                val atom = matcher.matchedAtom(ability.trigger, ability.binding, event, global.sourceId, global.controllerId, state)
                val fanOut = matcher.perAttackerFanOut(atom, ability.binding, event, global.sourceId, global.controllerId, state)
                if (fanOut != null) {
                    for (attackerId in fanOut) {
                        triggers.add(
                            PendingTrigger(
                                ability = ability,
                                sourceId = global.sourceId,
                                sourceName = global.sourceName,
                                controllerId = global.controllerId,
                                triggerContext = TriggerContext(triggeringEntityId = attackerId)
                            )
                        )
                    }
                    continue
                }
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = global.sourceId,
                        sourceName = global.sourceName,
                        controllerId = global.controllerId,
                        triggerContext = TriggerContext.fromEvent(event).let { context ->
                            val targets = (event as? SpellCastEvent)?.let {
                                matcher.capturedCastTargets(ability.trigger, it, state, global.sourceId, global.controllerId)
                            }
                            if (targets == null) context.withAttackersAgainstYou(
                                ability.trigger, event, global.sourceId, global.controllerId, state
                            ) else context.copy(
                                capturedEntityIds = targets,
                                capturedEntitySnapshots = copiableSnapshots(state, targets)
                            )
                        }
                    )
                )
            }
        }
    }

    /**
     * Detect the inherent speed trigger (Aetherdrift, CR 702.179d): "Whenever one or more opponents
     * lose life during your turn, if your speed is less than 4, your speed increases by 1."
     *
     * The rule gives this ability no source and one copy to every player with 1 or more speed, so
     * there is nothing on the battlefield to hang it off — it is synthesized here, per player, with
     * the *player entity* as its source. That choice is what makes the "triggers only once each turn"
     * clause work without new machinery: the generic `oncePerTurn` tracker is keyed on
     * `(sourceId, abilityId)`, so a stable ability id on the player entity gives exactly one fire per
     * player per turn, reset by the normal cleanup sweep. See [SpeedAbilities].
     *
     * Players with no speed have no such ability at all (CR 702.179b/d), which is the early-out here —
     * and also why a game with no Aetherdrift cards pays only one `hasSpeed` read per player per event.
     * The "during your turn" and "less than 4" clauses ride on the ability's intervening-if, applied
     * downstream by [TriggerMatcher.filterByTriggerCondition].
     */
    private fun detectInherentSpeedTriggers(
        state: GameState,
        event: EngineGameEvent,
        triggers: MutableList<PendingTrigger>
    ) {
        val ability = SpeedAbilities.inherentSpeedIncrease
        for (playerId in state.turnOrder) {
            if (!state.hasSpeed(playerId)) continue
            if (!matcher.matchesTrigger(
                    ability.trigger, ability.binding, event, playerId, playerId, state
                )
            ) continue
            triggers.add(
                PendingTrigger(
                    ability = ability,
                    sourceId = playerId,
                    sourceName = SpeedAbilities.SOURCE_NAME,
                    controllerId = playerId,
                    triggerContext = TriggerContext.fromEvent(event)
                )
            )
        }
    }

    /** Whether [ability], granted to the graveyard card [entityId], went with its other abilities (CR 613.7). */
    private fun grantLostInGraveyard(
        state: GameState,
        entityId: EntityId,
        ability: com.wingedsheep.sdk.scripting.TriggeredAbility,
        lostAt: Long,
    ): Boolean = state.grantedTriggeredAbilities.any {
        it.entityId == entityId && it.ability.id == ability.id && lostAt > (it.timestamp ?: Long.MIN_VALUE)
    }

    /**
     * Detect cycling triggers on the card that was cycled.
     * Cards like Renewed Faith have "When you cycle this card, you may gain 2 life."
     * The card is now in the graveyard, but its cycling trigger still fires.
     *
     * Only [TriggerBinding.SELF] cycle triggers belong here: an `ANY`-bound
     * [EventPattern.CycleEvent] is an observer ("whenever you cycle another card", Drannith
     * Stinger) owned by the battlefield pass. The card being cycled was in hand, not on the
     * battlefield, so its observer ability isn't functioning and must not fire off its own cycling.
     */
    private fun detectCyclingCardTriggers(
        state: GameState,
        statics: BattlefieldStaticsIndex,
        event: CardCycledEvent,
        triggers: MutableList<PendingTrigger>
    ) {
        val entityId = event.cardId
        val container = state.getEntity(entityId) ?: return
        val cardComponent = container.get<CardComponent>() ?: return

        // It triggers from the graveyard, so a card that lost its abilities there doesn't.
        if (state.projectedState.hasLostAbilitiesInGraveyard(entityId)) return
        val abilities = abilityResolver.getTriggeredAbilities(entityId, cardComponent.cardDefinitionId, state, statics)

        for (ability in abilities) {
            if (ability.trigger is EventPattern.CycleEvent && ability.binding == TriggerBinding.SELF) {
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = entityId,
                        sourceName = cardComponent.name,
                        controllerId = event.playerId,
                        // fromEvent, not a hand-built context: it also carries the X announced for
                        // an `{X}` cycling cost, which the payoff reads (Webstrike Elite's "mana
                        // value X" target filter, Valor's Flagship's "create X tokens").
                        triggerContext = TriggerContext.fromEvent(event)
                    )
                )
            }
        }
    }

    /**
     * The first move [entityId] made after the event at [eventIndex]: until then it was the object that
     * event left it as. A discard is announced before the move out of the hand it made, unless an
     * effect made it, so that move is part of the event and what it became is what an ability that
     * triggered on the discard finds (CR 400.7e).
     */
    private fun nextMoveAfter(events: List<EngineGameEvent>, eventIndex: Int, entityId: EntityId): ZoneChangeEvent? {
        val discarded = (events[eventIndex] as? CardsDiscardedEvent)?.cardIds.orEmpty()
        return events.subList(eventIndex + 1, events.size).filterIsInstance<ZoneChangeEvent>()
            .firstOrNull { it.entityId == entityId && !(entityId in discarded && it.fromZone == Zone.HAND) }
    }

    /**
     * Detect "when you discard this card" triggers on the card that was discarded (Edgar's
     * Awakening). The ability functions in hand but the card is already in the graveyard — or in
     * exile, if it also had madness — by the time the event fires, so the main index scan never
     * sees it. Mirrors [detectCyclingCardTriggers].
     *
     * Only [TriggerBinding.SELF] discard triggers belong here: an `ANY`-bound
     * [EventPattern.DiscardEvent] is an observer ("whenever you discard a card") owned by the
     * battlefield pass, and would fire twice if this pass also claimed it.
     *
     * The trigger's controller is the discarding player, which is what "when *you* discard this
     * card" means — an opponent's Mind Rot on your hand is your discard, and the card's owner is
     * the one holding it.
     */
    private fun detectSelfDiscardTriggers(
        state: GameState,
        statics: BattlefieldStaticsIndex,
        event: CardsDiscardedEvent,
        triggers: MutableList<PendingTrigger>
    ) {
        for (entityId in event.cardIds) {
            // A discard into an unrevealed hidden zone exposes no abilities to trigger from.
            if (entityId in event.undefinedCharacteristics) continue
            val container = state.getEntity(entityId) ?: continue
            val cardComponent = container.get<CardComponent>() ?: continue

            // As for a cycled card, it triggers from the graveyard the discard put it in.
            if (state.projectedState.hasLostAbilitiesInGraveyard(entityId)) continue
            val abilities =
                abilityResolver.getTriggeredAbilities(entityId, cardComponent.cardDefinitionId, state, statics)

            for (ability in abilities) {
                val discardTrigger = ability.trigger as? EventPattern.DiscardEvent ?: continue
                if (ability.binding != TriggerBinding.SELF) continue
                if (!matcher.discardCauseMatches(state, discardTrigger.cause, event)) continue
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = entityId,
                        sourceName = cardComponent.name,
                        controllerId = event.playerId,
                        triggerContext = TriggerContext.fromEvent(event)
                            .copy(triggeringEntityId = entityId)
                    )
                )
            }
        }
    }

    /**
     * Self-bound graveyard-to-hand triggers look back at the card that left the graveyard
     * (CR 603.10a). Only the moving card is inspected; unrelated draws do not scan any hands.
     * The owner controls the ability even when another player caused the return.
     */
    private fun isGraveyardToHandSelfTrigger(
        ability: com.wingedsheep.sdk.scripting.TriggeredAbility,
        event: EngineGameEvent,
        sourceId: EntityId
    ): Boolean = event is ZoneChangeEvent && event.fromZone == Zone.GRAVEYARD &&
        event.toZone == Zone.HAND && event.entityId == sourceId &&
        Zone.GRAVEYARD in ability.activeZones && ability.binding == TriggerBinding.SELF &&
        ability.trigger is EventPattern.ZoneChangeEvent

    private fun detectGraveyardToHandTriggers(
        state: GameState,
        statics: BattlefieldStaticsIndex,
        event: ZoneChangeEvent,
        triggers: MutableList<PendingTrigger>
    ) {
        // Looks back (CR 603.10a) to a card that had already lost the ability there (Yixlid Jailer).
        if (event.hadLostGraveyardAbilities) return
        val card = state.getEntity(event.entityId)?.get<CardComponent>() ?: return
        val abilities = abilityResolver.getTriggeredAbilities(event.entityId, card.cardDefinitionId, state, statics)
        for (ability in abilities) {
            if (Zone.GRAVEYARD !in ability.activeZones || ability.binding != TriggerBinding.SELF) continue
            val pattern = ability.trigger as? EventPattern.ZoneChangeEvent ?: continue
            if (!matcher.matchesZoneChangeTrigger(pattern, ability.binding, event,
                    event.entityId, event.ownerId, state)) continue
            triggers.add(PendingTrigger(
                ability = ability,
                sourceId = event.entityId,
                sourceName = event.entityName,
                controllerId = event.ownerId,
                triggerContext = TriggerContext.fromEvent(event)
            ))
        }
    }

    /**
     * Detect "when this card becomes plotted" triggers on the plotted card itself (e.g.,
     * Aloe Alchemist). After the plot special action resolves the card sits face up in exile,
     * not on the battlefield, so the main index scan never sees it. This mirrors
     * [detectCyclingCardTriggers]: read the plotted card's own triggered abilities and fire any
     * that key off [EventPattern.BecomesPlottedEvent].
     */
    private fun detectPlottedCardTriggers(
        state: GameState,
        statics: BattlefieldStaticsIndex,
        event: CardPlottedEvent,
        triggers: MutableList<PendingTrigger>
    ) {
        val entityId = event.cardId
        val container = state.getEntity(entityId) ?: return
        val cardComponent = container.get<CardComponent>() ?: return

        val abilities = abilityResolver.getTriggeredAbilities(entityId, cardComponent.cardDefinitionId, state, statics)

        for (ability in abilities) {
            if (ability.trigger is EventPattern.BecomesPlottedEvent) {
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = entityId,
                        sourceName = cardComponent.name,
                        controllerId = event.playerId,
                        triggerContext = TriggerContext(triggeringPlayerId = event.playerId)
                    )
                )
            }
        }
    }

    /**
     * The CR 702.35a madness trigger — "when this card is exiled this way, its owner may cast it by
     * paying [cost] rather than paying its mana cost. If that player doesn't, they put this card
     * into their graveyard."
     *
     * Synthesized rather than resolved off the card's script, because madness is a keyword the
     * engine drives (like Suspend and Paradigm) and its cost is the one stamped as the card was
     * exiled. Controlled by the card's *owner*, who is whom CR 702.35a offers the cast to, not
     * whoever caused the discard.
     */
    private fun detectMadnessCastTriggers(
        state: GameState,
        event: CardExiledWithMadnessEvent,
        triggers: MutableList<PendingTrigger>
    ) {
        // The card must still be the discarded-into-exile object; anything that moved it out of
        // exile in the same event batch has already stripped the marker.
        val container = state.getEntity(event.cardId) ?: return
        if (!container.has<MadnessExiledComponent>()) return
        // The cost comes off the fixed alternative cost stamped alongside the marker rather than
        // off the card's printed MadnessComponent: madness can also be *granted* (Falkenrath
        // Gorger), and the stamped cost is the one the cast will actually charge either way.
        val cost = container.get<PlayWithFixedAlternativeManaCostComponent>()?.fixedCost ?: return

        triggers.add(
            PendingTrigger(
                ability = Madness.castAbility(cost, container.get<MadnessComponent>()?.payLife ?: 0),
                sourceId = event.cardId,
                sourceName = event.cardName,
                controllerId = event.ownerId,
                triggerContext = TriggerContext(
                    triggeringEntityId = event.cardId,
                    triggeringPlayerId = event.ownerId
                )
            )
        )
    }

    /**
     * The CR 702.94a miracle trigger — "when you reveal this card this way, you may cast it by
     * paying [cost] rather than its mana cost."
     *
     * Synthesized rather than resolved off the card's script, like madness: miracle can be granted
     * (Lorehold, the Historian), and a card in hand has no generic trigger detection pass. The
     * reveal itself was the player's choice, made as the card was drawn; this only puts the
     * trigger on the stack for a card still in its owner's hand.
     */
    private fun detectMiracleCastTriggers(
        state: GameState,
        event: CardRevealedForMiracleEvent,
        triggers: MutableList<PendingTrigger>
    ) {
        if (event.cardId !in state.getZone(com.wingedsheep.engine.state.ZoneKey(event.playerId, Zone.HAND))) return
        triggers.add(
            PendingTrigger(
                ability = Miracle.castAbility(event.cost),
                sourceId = event.cardId,
                sourceName = event.cardName,
                controllerId = event.playerId,
                triggerContext = TriggerContext(
                    triggeringEntityId = event.cardId,
                    triggeringPlayerId = event.playerId
                )
            )
        )
    }

    /**
     * Detect "whenever one or more [filter] cards are put into your graveyard from your library"
     * batching triggers. Groups all library→graveyard zone changes by owner and fires matching
     * triggers at most once per controller, regardless of how many cards were moved.
     */
    private fun detectLibraryToGraveyardBatchTriggers(
        state: GameState,
        events: List<EngineGameEvent>,
        triggers: MutableList<PendingTrigger>,
        index: TriggerIndex
    ) {
        // Collect all library→graveyard zone change events, grouped by owner
        val libToGravByOwner = mutableMapOf<EntityId, MutableList<ZoneChangeEvent>>()
        for (event in events) {
            if (event is ZoneChangeEvent && event.fromZone == Zone.LIBRARY && event.toZone == Zone.GRAVEYARD) {
                libToGravByOwner.getOrPut(event.ownerId) { mutableListOf() }.add(event)
            }
        }
        if (libToGravByOwner.isEmpty()) return

        // Check battlefield permanents with library-to-graveyard batch triggers
        for (entry in index.getEntitiesForCategory(TriggerCategory.LIBRARY_TO_GRAVEYARD)) {
            for (ability in entry.abilities) {
                val trigger = ability.trigger
                if (trigger !is EventPattern.CardsPutIntoGraveyardFromLibraryEvent) continue

                // This trigger watches the controller's own graveyard
                val controllerId = entry.controllerId
                val ownerEvents = libToGravByOwner[controllerId] ?: continue

                // The milled cards matching the filter. These "caused" the trigger and are exposed
                // to the payoff via TRIGGER_CAPTURED_COLLECTION (a single trigger event fires once
                // for the whole batch, CR 603.2c) so an effect can act on exactly them — e.g. Hedge
                // Shredder's "put them onto the battlefield tapped".
                val matchingIds = ownerEvents.filter { event ->
                    if (trigger.filter == GameObjectFilter.Any) return@filter true
                    val cardComponent = state.getEntity(event.entityId)?.get<CardComponent>()
                        ?: return@filter false
                    trigger.filter.cardPredicates.all { predicate ->
                        when (predicate) {
                            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsCreature ->
                                cardComponent.typeLine.isCreature
                            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsLand ->
                                cardComponent.typeLine.isLand
                            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsNonland ->
                                !cardComponent.typeLine.isLand
                            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasSubtype ->
                                cardComponent.typeLine.hasSubtype(predicate.subtype)
                            else -> true
                        }
                    }
                }.map { it.entityId }

                if (matchingIds.isNotEmpty()) {
                    triggers.add(
                        PendingTrigger(
                            ability = ability,
                            sourceId = entry.entityId,
                            sourceName = entry.cardComponent.name,
                            controllerId = controllerId,
                            triggerContext = TriggerContext(capturedEntityIds = matchingIds)
                        )
                    )
                }
            }
        }
    }

    /**
     * Detect "whenever one or more [filter] cards are put into your graveyard from anywhere"
     * batching triggers. Groups all to-graveyard zone changes by the owner of the moved card
     * and fires matching triggers at most once per controller, regardless of how many cards
     * were moved or from which source zones. The trigger's `player` picks whose graveyards
     * count: yours, or any ("graveyards" — still once per batch).
     */
    private fun detectAnyToGraveyardBatchTriggers(
        state: GameState,
        events: List<EngineGameEvent>,
        triggers: MutableList<PendingTrigger>,
        index: TriggerIndex
    ) {
        // Collect all zone change events targeting graveyard, grouped by owner
        val toGravByOwner = mutableMapOf<EntityId, MutableList<ZoneChangeEvent>>()
        for (event in events) {
            if (event is ZoneChangeEvent && event.toZone == Zone.GRAVEYARD && event.fromZone != Zone.GRAVEYARD) {
                toGravByOwner.getOrPut(event.ownerId) { mutableListOf() }.add(event)
            }
        }
        if (toGravByOwner.isEmpty()) return

        for (entry in index.getEntitiesForCategory(TriggerCategory.ANY_TO_GRAVEYARD)) {
            for (ability in entry.abilities) {
                val trigger = ability.trigger
                if (trigger !is EventPattern.CardsPutIntoGraveyardEvent) continue

                val controllerId = entry.controllerId
                val ownerEvents = when (trigger.player) {
                    Player.You -> toGravByOwner[controllerId] ?: continue
                    Player.Any -> toGravByOwner.values.flatten()
                    else -> error("CardsPutIntoGraveyardEvent: unsupported player ${trigger.player}")
                }

                // Which of the moved cards match the filter
                val matchingIds = ownerEvents
                    .filter { event -> cardMatchesGraveyardBatchFilter(state, event.entityId, trigger.filter) }
                    .map { it.entityId }
                val hasMatch = matchingIds.isNotEmpty()
                if (hasMatch && trigger.firstTimeEachTurn &&
                    matchedGraveyardEarlierThisTurn(state, controllerId, ownerEvents, trigger.filter)
                ) continue

                if (hasMatch) {
                    triggers.add(
                        PendingTrigger(
                            ability = ability,
                            sourceId = entry.entityId,
                            sourceName = entry.cardComponent.name,
                            controllerId = controllerId,
                            triggerContext = TriggerContext(capturedEntityIds = matchingIds),
                            graveyardBatchCauseIds = matchingIds
                        )
                    )
                }
            }
        }
    }

    /**
     * Detect "whenever one or more cards leave your graveyard" batching triggers
     * (e.g., Attuned Hunter, Kishla Skimmer, Kheru Goldkeeper).
     *
     * Groups all from-graveyard zone changes by the owner of that graveyard ("your graveyard")
     * and fires the trigger at most once per controller, regardless of how many matching cards
     * left or where they went (cast/exiled/reanimated/returned to hand). The "during your turn"
     * restriction is expressed on the card as `triggerRestriction = Conditions.IsYourTurn`, and
     * "only once each turn" via `oncePerTurn = true`, both applied later in detectTriggers.
     */
    private fun detectCardsLeftGraveyardBatchTriggers(
        state: GameState,
        events: List<EngineGameEvent>,
        triggers: MutableList<PendingTrigger>,
        index: TriggerIndex
    ) {
        // Collect all zone change events leaving a graveyard, grouped by the graveyard's owner
        val fromGravByOwner = mutableMapOf<EntityId, MutableList<ZoneChangeEvent>>()
        for (event in events) {
            if (event is ZoneChangeEvent && event.fromZone == Zone.GRAVEYARD && event.toZone != Zone.GRAVEYARD) {
                fromGravByOwner.getOrPut(event.ownerId) { mutableListOf() }.add(event)
            }
        }
        if (fromGravByOwner.isEmpty()) return

        for (entry in index.getEntitiesForCategory(TriggerCategory.CARDS_LEFT_GRAVEYARD)) {
            // CR 603.10a checks the battlefield immediately before cards leave the graveyard.
            // A creature returning from there cannot witness its own return (Skeleton Crew).
            if (fromGravByOwner.values.any { moves ->
                    moves.any { it.entityId == entry.entityId && it.toZone == Zone.BATTLEFIELD }
                }) continue
            for (ability in entry.abilities) {
                val trigger = ability.trigger
                if (trigger !is EventPattern.CardsLeftYourGraveyardEvent) continue

                val controllerId = entry.controllerId
                val ownerEvents = fromGravByOwner[controllerId] ?: continue
                val matching = ownerEvents.filter { event ->
                    cardMatchesGraveyardBatchFilter(state, event.entityId, trigger.filter)
                }
                if (matching.isNotEmpty()) {
                    triggers.add(
                        PendingTrigger(
                            ability = ability,
                            sourceId = entry.entityId,
                            sourceName = entry.cardComponent.name,
                            controllerId = controllerId,
                            triggerContext = TriggerContext(capturedEntityIds = matching.map { it.entityId })
                        )
                    )
                }
            }
        }
    }

    /**
     * Detect "whenever one or more cards are put into exile from graveyards and/or the
     * battlefield" batching triggers (Ketramose, the New Dawn).
     *
     * Unlike the graveyard batch passes this is **not** scoped to one player's zone — the printed
     * text says "graveyards" (plural) and doesn't restrict whose battlefield the permanent left,
     * so every exile out of a watched zone counts for every controller with the trigger. The batch
     * fires at most once per detection pass (CR 603.2c), no matter how many cards moved or which
     * of the watched zones they came from.
     *
     * The "during your turn" restriction is expressed on the card as
     * `triggerRestriction = Conditions.IsYourTurn` and applied later in detectTriggers.
     */
    private fun detectCardsPutIntoExileBatchTriggers(
        state: GameState,
        events: List<EngineGameEvent>,
        triggers: MutableList<PendingTrigger>,
        index: TriggerIndex
    ) {
        val exiled = events.filterIsInstance<ZoneChangeEvent>()
            .filter { it.toZone == Zone.EXILE && it.fromZone != Zone.EXILE }
        if (exiled.isEmpty()) return

        fun observe(
            ability: TriggeredAbility,
            id: EntityId,
            name: String,
            controller: EntityId,
            departure: ZoneChangeEvent? = null,
        ) {
            val trigger = ability.trigger as? EventPattern.CardsPutIntoExileEvent ?: return
            val watchesDepartures = Zone.BATTLEFIELD in trigger.exiledByYourEffectFrom
            if (departure != null && !watchesDepartures) return
            val matching = exiled.filter { event ->
                event.fromZone in trigger.fromZones &&
                    (event.fromZone !in trigger.fromYourZones || event.ownerId == controller) &&
                    (event.fromZone !in trigger.exiledByYourEffectFrom || event.exiledByEffect == controller) &&
                    (event.fromZone != Zone.BATTLEFIELD || event.isBattlefieldDeparture) &&
                    exileBatchOwnershipMatches(state, event, trigger.filter, controller) &&
                    ((trigger.includeTokens && trigger.filter == GameObjectFilter.Any) ||
                        cardMatchesGraveyardBatchFilter(state, event.entityId, trigger.filter, trigger.includeTokens))
            }
            if (matching.isEmpty()) return

            // Separate instructions can exile permanents at different times in one resolution.
            // The pre-move snapshot identifies which departures really happened together.
            val groups = if (watchesDepartures) matching.groupBy { it.lastKnown?.lookBackGrants?.event }.values
                else listOf(matching)
            for (group in groups) {
                // A blinked source sees its own departure as its old battlefield object.
                if (departure != null && departure !in group) continue
                if (departure == null && watchesDepartures && group.any { it.entityId == id }) continue
                val source = if (departure == null) state.objectRef(id) else departure.oldObject
                triggers.add(PendingTrigger(
                    ability = ability,
                    sourceId = id,
                    sourceName = name,
                    controllerId = controller,
                    sourceBattlefieldTimestamp = departure?.lastKnown?.battlefieldEntryTimestamp,
                    lastKnownSourceSnapshot = departure?.lastKnown,
                    objectReferences = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(
                        captured = true, origin = source, source = source,
                    ),
                    triggerContext = TriggerContext(capturedEntityIds = group.map { it.entityId }),
                ))
            }
        }
        for (entry in index.getEntitiesForCategory(TriggerCategory.CARDS_EXILED_BATCH)) {
            for (ability in entry.abilities) observe(ability, entry.entityId, entry.cardComponent.name, entry.controllerId)
        }
        for (event in exiled) {
            if (!event.isBattlefieldDeparture || event.exiledByEffect == null) continue
            val snapshot = event.lastKnown ?: continue
            val definition = snapshot.cardDefinitionId ?: continue
            val controller = snapshot.controllerId ?: event.ownerId
            if (controller != event.exiledByEffect) continue
            for (ability in abilityResolver.getDepartedTriggeredAbilities(event, definition, state, index.statics)) {
                observe(ability, event.entityId, event.entityName, controller, event)
            }
        }
    }

    /**
     * Whether the object this [event] moved into exile satisfies [filter]'s controller predicate for
     * a trigger controlled by [observerId].
     *
     * The object is already in exile when this runs, so control is read from last-known information
     * (CR 603.10) for a battlefield exit and from ownership for every other zone — a card in a
     * graveyard, hand or library has no controller, and "creature cards in **your** graveyard" is a
     * statement about whose graveyard it is. Predicates the exile batch can't meaningfully answer
     * (the target-relative ones, which have no target at detection time) fall through as matching,
     * the same way [cardMatchesGraveyardBatchFilter] treats card predicates it doesn't model.
     */
    private fun exileBatchOwnershipMatches(
        state: GameState,
        event: ZoneChangeEvent,
        filter: GameObjectFilter,
        observerId: EntityId
    ): Boolean {
        val holderId = if (event.fromZone == Zone.BATTLEFIELD) {
            event.lastKnown?.controllerId ?: event.ownerId
        } else {
            event.ownerId
        }
        return when (filter.controllerPredicate) {
            ControllerPredicate.ControlledByYou -> holderId == observerId
            ControllerPredicate.ControlledByOpponent -> state.areOpponents(holderId, observerId)
            else -> true
        }
    }

    /**
     * Whether the card now identified by [entityId] (which may have moved to a new zone)
     * matches [filter] for graveyard batching triggers. Card-characteristic predicates are
     * evaluated against the card's base [CardComponent]; [GameObjectFilter.Any] always matches.
     */
    /**
     * "For the first time each turn": did a card matching [filter] reach [ownerId]'s graveyard this
     * turn *before* the current batch? The owner's [CardsPutIntoGraveyardThisTurnComponent] already
     * lists this batch's arrivals (the move recorded them), so they are taken off the tail once per
     * event before the earlier history is searched.
     */
    private fun matchedGraveyardEarlierThisTurn(
        state: GameState,
        ownerId: EntityId,
        batch: List<ZoneChangeEvent>,
        filter: GameObjectFilter
    ): Boolean {
        val arrivals = state.getEntity(ownerId)?.get<CardsPutIntoGraveyardThisTurnComponent>()?.cardIds
            ?: return false
        val earlier = arrivals.toMutableList()
        for (event in batch) {
            val at = earlier.lastIndexOf(event.entityId)
            if (at >= 0) earlier.removeAt(at)
        }
        return earlier.any { cardMatchesGraveyardBatchFilter(state, it, filter) }
    }

    private fun cardMatchesGraveyardBatchFilter(
        state: GameState,
        entityId: EntityId,
        filter: GameObjectFilter,
        includeTokens: Boolean = false
    ): Boolean {
        // Tokens aren't cards (CR 111.6), so a token put into a graveyard never satisfies a
        // "one or more [permanent] cards are put into your graveyard" trigger — even though it
        // momentarily occupies the graveyard zone before CR 704.5s/111.7 sweeps it away (which
        // is also why it can still be present here at trigger-detection time). [includeTokens]
        // is the opposite reading, for a trigger whose printed noun is permanents rather than
        // cards ("one or more creatures you control … are put into exile").
        val entity = state.getEntity(entityId) ?: return false
        if (!includeTokens && (entity.has<TokenComponent>() || entity.isCopyOfSpell())) return false
        if (filter == GameObjectFilter.Any) return true
        val cardComponent = entity.get<CardComponent>() ?: return false
        return filter.cardPredicates.all { predicate ->
            when (predicate) {
                is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsCreature ->
                    cardComponent.typeLine.isCreature
                is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsArtifact ->
                    cardComponent.typeLine.isArtifact
                is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsEnchantment ->
                    cardComponent.typeLine.isEnchantment
                is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsLand ->
                    cardComponent.typeLine.isLand
                is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsPlaneswalker ->
                    com.wingedsheep.sdk.core.CardType.PLANESWALKER in cardComponent.typeLine.cardTypes
                is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsBattle ->
                    cardComponent.typeLine.isBattle
                is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsKindred ->
                    cardComponent.typeLine.isKindred
                is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsPermanent ->
                    cardComponent.typeLine.isPermanent
                is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsNonland ->
                    !cardComponent.typeLine.isLand
                is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsNoncreature ->
                    !cardComponent.typeLine.isCreature
                is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsNonartifact ->
                    !cardComponent.typeLine.isArtifact
                is com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasSubtype ->
                    cardComponent.typeLine.hasSubtype(predicate.subtype)
                else -> true
            }
        }
    }

    /**
     * Turn each [ReflexiveAbilityTriggeredEvent] into a real [PendingTrigger] for the reflexive
     * ("when you do") half of a `ReflexiveTriggerEffect` (CR 603.12). Unlike every other detector
     * in this file, this doesn't scan [TriggerIndex] for a matching registered ability — the event
     * itself unconditionally IS the trigger, carrying its own effect/target requirements/pipeline
     * state, so one `PendingTrigger` is built directly per event. Placing it through the normal
     * `TriggerProcessor`/`StackResolver` pipeline (rather than resolving inline, as the old
     * `ReflexiveTriggerEffectExecutor` did) is what gives opponents the real priority window CR
     * 603.12 requires between the reflexive ability's target being locked in and it resolving.
     */
    private fun detectReflexiveTriggers(
        events: List<EngineGameEvent>,
        triggers: MutableList<PendingTrigger>
    ) {
        for (event in events) {
            if (event !is ReflexiveAbilityTriggeredEvent) continue
            val reqs = event.reflexiveTargetRequirements
            val syntheticAbility = TriggeredAbility.create(
                id = AbilityId("reflexive"),
                // Never re-matched — this PendingTrigger is constructed directly, bypassing the
                // usual TriggerIndex scan, so the trigger pattern itself is inert.
                trigger = EventPattern.DamageEvent(),
                effect = event.reflexiveEffect,
                targetRequirement = reqs.firstOrNull(),
                additionalTargetRequirements = reqs.drop(1),
                descriptionOverride = event.descriptionOverride ?: event.reflexiveEffect.description
            )
            triggers.add(
                PendingTrigger(
                    ability = syntheticAbility,
                    sourceId = event.sourceId,
                    sourceName = event.sourceName,
                    controllerId = event.controllerId,
                    granterId = event.granterId,
                    triggerContext = events.filterIsInstance<ZoneChangeEvent>().firstOrNull {
                        it.oldObject != null && it.oldObject == event.carriedObjectReferences.triggering
                    }?.lastKnown?.let { snapshot -> event.carriedTriggerContext.copy(
                        triggeringLastKnownSnapshot = snapshot,
                        lastKnownPower = snapshot.power, lastKnownToughness = snapshot.toughness,
                    ) } ?: event.carriedTriggerContext,
                    carriedPipeline = event.carriedPipeline,
                    objectReferences = event.carriedObjectReferences.copy(captured = true)
                )
            )
        }
    }

    /**
     * Detect "whenever you sacrifice one or more [permanents]" batching triggers
     * (ANY binding) and "when you sacrifice this" self-targeted triggers (SELF binding).
     *
     * For ANY binding: groups PermanentsSacrificedEvent by controller and fires the
     * trigger at most once per controller, regardless of how many sacrifice events
     * occurred.
     *
     * For SELF binding: fires once per sacrificed permanent that has a matching trigger.
     * The source has already moved to the graveyard by the time detection runs, so it
     * is not in the trigger index — abilities are looked up directly by card definition.
     */
    private fun detectSacrificeBatchTriggers(
        state: GameState,
        events: List<EngineGameEvent>,
        triggers: MutableList<PendingTrigger>,
        index: TriggerIndex
    ) {
        // Collect all sacrifice events, grouped by controller
        val sacrificeByController = mutableMapOf<EntityId, MutableList<PermanentsSacrificedEvent>>()
        for (event in events) {
            if (event is PermanentsSacrificedEvent) {
                sacrificeByController.getOrPut(event.playerId) { mutableListOf() }.add(event)
            }
        }
        if (sacrificeByController.isEmpty()) return
        // A sacrificed token can cease to exist (CR 704.5d) before detection runs — a Saga token
        // sacrificed by CR 714.4 in the same state-based-action pass — so the filter falls back to
        // its battlefield-exit snapshot.
        val departures = events.filterIsInstance<ZoneChangeEvent>()
            .filter { it.isBattlefieldDeparture && it.lastKnown != null }.associateBy { it.entityId }
        val departed = departures.mapValues { it.value.lastKnown!! }

        // ANY binding: check battlefield permanents with sacrifice batch triggers
        for (entry in index.getEntitiesForCategory(TriggerCategory.SACRIFICE)) {
            for (ability in entry.abilities) {
                val trigger = ability.trigger
                if (trigger !is EventPattern.PermanentsSacrificedEvent) continue
                // ANY ("a permanent, incl. itself") and OTHER ("another permanent", excl. itself)
                // both watch sacrifices while the source is on the battlefield. SELF is handled by
                // the self-sacrifice pass below (the source has left the battlefield by then).
                if (ability.binding != TriggerBinding.ANY && ability.binding != TriggerBinding.OTHER) continue

                // Whose sacrifices this trigger watches (see sacrificersWatchedBy).
                val controllerId = entry.controllerId
                val watchedPlayers =
                    sacrificersWatchedBy(state, controllerId, trigger.sacrificedBy, sacrificeByController)

                for (sacrificingPlayerId in watchedPlayers) {
                    val playerEvents = sacrificeByController[sacrificingPlayerId] ?: continue

                    // Find the matching sacrificed permanents. The first match is bound as the
                    // triggering entity so payoffs can read "its mana value / power" off the
                    // sacrificed creature (e.g. Rakdos, the Muscle — "exile cards equal to its mana
                    // value"). Characteristics like mana value survive in the graveyard via the
                    // card's CardComponent; P/T payoffs should use a captured snapshot instead.
                    val matchingSacrificed = playerEvents.flatMap { event ->
                        event.permanentIds.filter { permanentId ->
                            sacrificedPermanentMatchesFilter(state, permanentId, trigger.filter, departed[permanentId], PredicateContext(controllerId = controllerId, sourceId = entry.entityId))
                        }
                    }.let { matches ->
                        // "another" (OTHER) excludes the source sacrificing itself. The source is on
                        // the battlefield in this pass, so it won't be in the batch — but guard anyway.
                        if (ability.binding == TriggerBinding.OTHER) matches.filter { it != entry.entityId }
                        else matches
                    }

                    if (matchingSacrificed.isEmpty()) continue

                    // Per-permanent template ("a/another permanent") fires once for EACH matching
                    // permanent (CR 603.2c); batch template ("one or more permanents") fires once.
                    // The triggering entity is bound so payoffs can read "its mana value / power"
                    // off the sacrificed permanent (e.g. Rakdos, the Muscle); characteristics like
                    // mana value survive in the graveyard via the card's CardComponent.
                    val triggeringPermanents =
                        if (trigger.perPermanent) matchingSacrificed else listOf(matchingSacrificed.first())
                    for (triggeringPermanentId in triggeringPermanents) {
                        triggers.add(
                            PendingTrigger(
                                ability = ability,
                                sourceId = entry.entityId,
                                sourceName = entry.cardComponent.name,
                                controllerId = controllerId,
                                triggerContext = TriggerContext(
                                    triggeringEntityId = triggeringPermanentId,
                                    triggeringPlayerId = sacrificingPlayerId
                                )
                            )
                        )
                    }
                }
            }
        }

        // Self-sacrifice: when a permanent with a sacrifice trigger is itself sacrificed it has
        // already left the battlefield, so it isn't in the index and the loop above (which iterates
        // the battlefield index) can't catch it. Look up triggered abilities directly from each
        // sacrificed permanent instead. SELF ("whenever you sacrifice this permanent") and ANY
        // ("whenever you sacrifice a <filter>") include the source sacrificing itself; OTHER
        // ("another") excludes it but a source sacrificed *alongside* other permanents still reacts
        // to those others (Mazirek/Zhao sacrificed in the same batch as its fodder).
        for ((controllerId, controllerEvents) in sacrificeByController) {
            for (event in controllerEvents) {
                for (permanentId in event.permanentIds) {
                    val container = state.getEntity(permanentId) ?: continue
                    val cardComponent = container.get<CardComponent>() ?: continue

                    val abilities = departedAbilities(
                        state, index.statics, permanentId, departures[permanentId], cardComponent.cardDefinitionId
                    )
                    for (ability in abilities) {
                        val trigger = ability.trigger
                        if (trigger !is EventPattern.PermanentsSacrificedEvent) continue
                        if (Zone.BATTLEFIELD !in ability.activeZones) continue

                        // Sacrifice triggers look back in time (CR 603.10a): the source sees every
                        // permanent sacrificed simultaneously with it, not only its own controller's.
                        // An each-player edict that takes the source alongside an opponent's
                        // creature still lets "whenever a player / an opponent sacrifices…"
                        // (Fumulus, the Infestation) see that creature. Same player scoping as the
                        // battlefield pass, one pass per watched sacrificer.
                        val watchedPlayers =
                            sacrificersWatchedBy(state, controllerId, trigger.sacrificedBy, sacrificeByController)
                        for (sacrificingPlayerId in watchedPlayers) {
                            val batchPermanentIds =
                                sacrificeByController[sacrificingPlayerId]?.flatMap { it.permanentIds } ?: continue

                            // ANY counts itself, OTHER excludes it ("one or more other creatures" —
                            // Forge Boss sacrificed with its fodder still sees the fodder), SELF only
                            // itself.
                            val eligible = batchPermanentIds.filter { pid ->
                                sacrificedPermanentMatchesFilter(state, pid, trigger.filter, departed[pid], PredicateContext(controllerId = controllerId, sourceId = permanentId)) &&
                                    when (ability.binding) {
                                        TriggerBinding.SELF -> pid == permanentId
                                        TriggerBinding.OTHER -> pid != permanentId
                                        else -> true
                                    }
                            }
                            // Per-permanent template ("a/another permanent") fires once per matching
                            // batch member (CR 603.2c); batch template ("one or more") fires once,
                            // binding the source itself when it qualifies (Esoteric Duplicator's "that
                            // artifact"), else the first matching batch-mate.
                            val triggeringPermanents =
                                if (trigger.perPermanent) eligible
                                else listOfNotNull(eligible.firstOrNull { it == permanentId } ?: eligible.firstOrNull())
                            for (triggeringPermanentId in triggeringPermanents) {
                                triggers.add(
                                    PendingTrigger(
                                        ability = ability,
                                        sourceId = permanentId,
                                        sourceName = cardComponent.name,
                                        controllerId = controllerId,
                                        triggerContext = TriggerContext(
                                            triggeringEntityId = triggeringPermanentId,
                                            triggeringPlayerId = sacrificingPlayerId
                                        )
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * The triggered abilities of [permanentId], which an event of this batch took off the battlefield:
     * those it had as it left ([departure], CR 603.10a), so none of its printed ones when it was face
     * down or had lost them. Without a departure record, what its card says now.
     */
    private fun departedAbilities(
        state: GameState,
        statics: BattlefieldStaticsIndex,
        permanentId: EntityId,
        departure: ZoneChangeEvent?,
        cardDefinitionId: String,
    ): List<TriggeredAbility> =
        if (departure == null) abilityResolver.getTriggeredAbilities(permanentId, cardDefinitionId, state, statics)
        else abilityResolver.getDepartedTriggeredAbilities(
            departure, departure.lastKnown?.cardDefinitionId ?: cardDefinitionId, state, statics
        )

    /**
     * The players whose sacrifices a [EventPattern.PermanentsSacrificedEvent] trigger controlled by
     * [controllerId] watches, among those who sacrificed in this batch. [Player.You] (default) is the
     * controller's own ("Whenever you sacrifice…"); [Player.Each] is every player's ("Whenever a
     * player sacrifices…", Zodiark); [Player.EachOpponent] is the controller's opponents' ("Whenever
     * an opponent sacrifices…", Vengeful Tracker). Multi-player scopes fire once per sacrificing player.
     */
    private fun sacrificersWatchedBy(
        state: GameState,
        controllerId: EntityId,
        sacrificedBy: Player,
        sacrificeByController: Map<EntityId, List<PermanentsSacrificedEvent>>
    ): List<EntityId> = when (sacrificedBy) {
        Player.Each -> sacrificeByController.keys.toList()
        // CR 102.3 — teammates are not opponents, so go through getOpponents rather than
        // "everyone but me".
        Player.EachOpponent -> state.getOpponents(controllerId).filter { sacrificeByController.containsKey(it) }
        else -> if (sacrificeByController.containsKey(controllerId)) listOf(controllerId) else emptyList()
    }

    /**
     * Detect "whenever one or more [filtered] permanents become tapped" batching triggers
     * (`TapEvent(batch = true)`, ANY binding — Deeproot Pilgrimage). A simultaneous tap of several
     * matching permanents (attacking, convoke, crew) emits several [TappedEvent]s in one batch; this
     * fires the trigger **once** for that batch, not once per permanent (the over-count the per-event
     * path — which skips batch taps — would produce). The filter (e.g. "nontoken Merfolk you
     * control") is evaluated against projected state relative to the source's controller.
     */
    private fun detectTapBatchTriggers(
        state: GameState,
        events: List<EngineGameEvent>,
        triggers: MutableList<PendingTrigger>,
        index: TriggerIndex
    ) {
        val tapEvents = events.filterIsInstance<TappedEvent>()
        if (tapEvents.isEmpty()) return

        for (entry in index.getEntitiesForCategory(TriggerCategory.TAPPED)) {
            for (ability in entry.abilities) {
                val trigger = ability.trigger
                if (trigger !is EventPattern.TapEvent || !trigger.batch) continue
                // Batch tap triggers are "one or more … become tapped" observers (ANY binding).
                if (ability.binding != TriggerBinding.ANY) continue

                // "Whenever you tap one or more …" (Sharae of Numbing Depths) — only the taps this
                // trigger's controller caused count toward the batch. A batch mixing tappers is
                // therefore narrowed, not discarded, before the filter runs. The tap *cause*
                // narrows the same way: a batch that also contains taps from an unnamed cause still
                // fires a "to pay a teamwork cost" batch trigger, on its teamwork taps alone.
                val tapper = trigger.tapper
                // No `firstTimeEachTurn` axis here: it is per-permanent and `TapEvent` rejects it
                // alongside `batch`, so a batch trigger can never carry it.
                val tappedIds = tapEvents.filter { event ->
                    if (!trigger.matchesCause(event.reason)) return@filter false
                    if (tapper == null) return@filter true
                    event.tappedById != null &&
                        matcher.matchesPlayer(state, tapper, event.tappedById, entry.controllerId)
                }.map { it.entityId }
                if (tappedIds.isEmpty()) continue

                val filter = trigger.filter
                val matched = if (filter == null) {
                    tappedIds
                } else {
                    val predicateContext = com.wingedsheep.engine.handlers.PredicateContext(
                        controllerId = entry.controllerId,
                        sourceId = entry.entityId
                    )
                    tappedIds.filter { tappedId ->
                        predicateEvaluator.matches(
                            state, state.projectedState, tappedId, filter, predicateContext
                        )
                    }
                }
                if (matched.isEmpty()) continue

                // Fire once for the whole batch; bind the first matching permanent as the triggering
                // entity so any "it" payoff has a referent (CR 603.2c).
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = entry.entityId,
                        sourceName = entry.cardComponent.name,
                        controllerId = entry.controllerId,
                        triggerContext = TriggerContext(triggeringEntityId = matched.first())
                    )
                )
            }
        }
    }

    /**
     * Detect "one or more … become the target of a spell or ability" batching triggers
     * (`BecomesTargetEvent(batch = true)` — Leyline of Combustion).
     *
     * A spell or ability emits one engine `BecomesTargetEvent` per distinct target as it is put on
     * the stack, so the events are grouped by the targeting object and the trigger fires once per
     * group in which at least one target passes every per-target axis (the same matcher the
     * per-event path uses). Two spells targeting in the same event list are two groups, so two
     * firings. The first matching target is the triggering entity, and its event supplies the
     * targeting object ("that spell or ability") the payoff reads.
     */
    private fun detectBecomesTargetBatchTriggers(
        state: GameState,
        events: List<EngineGameEvent>,
        triggers: MutableList<PendingTrigger>,
        index: TriggerIndex
    ) {
        val targetEvents = events.filterIsInstance<com.wingedsheep.engine.core.BecomesTargetEvent>()
        if (targetEvents.isEmpty()) return
        val byTargetingObject = targetEvents.groupBy { it.sourceEntityId }

        for (entry in entriesAsOfAny(state, targetEvents, index.getEntitiesForCategory(TriggerCategory.BECOMES_TARGET))) {
            for (ability in entry.abilities) {
                val trigger = ability.trigger
                if (trigger !is EventPattern.BecomesTargetEvent || !trigger.batch) continue
                // "One or more … become the target" is an observer wording (ANY binding).
                if (ability.binding != TriggerBinding.ANY) continue
                val perTarget = trigger.copy(batch = false)

                for (group in byTargetingObject.values) {
                    val first = group.firstOrNull { event ->
                        ConditionalSelfGrants.hadAt(
                            event, entry.entityId, ability, entry.cardComponent.cardDefinitionId, cardRegistry
                        ) && matcher.matchesBecomesTargetTrigger(
                            perTarget, TriggerBinding.ANY, event, entry.entityId, entry.controllerId, state
                        )
                    } ?: continue
                    triggers.add(
                        PendingTrigger(
                            ability = ability,
                            sourceId = entry.entityId,
                            sourceName = entry.cardComponent.name,
                            controllerId = entry.controllerId,
                            triggerContext = TriggerContext.fromEvent(first)
                        )
                    )
                }
            }
        }
    }

    /**
     * Detect "whenever one or more [players] lose life" / "… each lose exactly N life" batching
     * triggers (`LifeLossEvent(batch = true)` — Ob Nixilis, Captive Kingpin).
     *
     * One action's event list can hold several life-loss *occurrences*, and the trigger fires once
     * per occurrence in which a matching player lost life (with `exactAmount`, exactly that much):
     *  - all damage in the list is one simultaneous occurrence, summed per player, so combat damage
     *    from three 1/1s is one loss of 3 (Ob Nixilis ruling). First-strike and regular damage are
     *    separate steps, so they arrive in separate lists.
     *  - every other loss ("loses N life", radiation, a life payment) is split into runs: one
     *    instruction makes each affected player lose life once, so a run ends when a player repeats —
     *    "each opponent loses 1 life" is one occurrence, "loses 1 life, then loses 1 life" is two.
     *
     * However many players qualify within an occurrence, it fires once; the first qualifying player
     * and their total are bound as the triggering player and `damageAmount`.
     */
    private fun detectLifeLossBatchTriggers(
        state: GameState,
        events: List<EngineGameEvent>,
        triggers: MutableList<PendingTrigger>,
        index: TriggerIndex
    ) {
        val occurrences = lifeLossOccurrences(events)
        if (occurrences.isEmpty()) return

        for (entry in index.getEntitiesForCategory(TriggerCategory.LIFE_LOSS)) {
            for (ability in entry.abilities) {
                val trigger = ability.trigger
                if (trigger !is EventPattern.LifeLossEvent || !trigger.batch) continue
                val exact = trigger.exactAmount
                for (totals in occurrences) {
                    val hit = totals.entries.firstOrNull { (playerId, lost) ->
                        (exact == null || lost == exact) &&
                            matcher.matchesPlayer(state, trigger.player, playerId, entry.controllerId)
                    } ?: continue
                    triggers.add(
                        PendingTrigger(
                            ability = ability,
                            sourceId = entry.entityId,
                            sourceName = entry.cardComponent.name,
                            controllerId = entry.controllerId,
                            triggerContext = TriggerContext(
                                triggeringEntityId = hit.key,
                                triggeringPlayerId = hit.key,
                                damageAmount = hit.value
                            )
                        )
                    )
                }
            }
        }
    }

    /** Partitions an action's life loss into occurrences, each a per-player total; see [detectLifeLossBatchTriggers]. */
    private fun lifeLossOccurrences(events: List<EngineGameEvent>): List<Map<EntityId, Int>> {
        var damage: MutableMap<EntityId, Int>? = null
        val occurrences = mutableListOf<Map<EntityId, Int>>()
        var run: MutableMap<EntityId, Int>? = null
        for (event in events) {
            if (event !is LifeChangedEvent || event.reason == LifeChangeReason.LIFE_GAIN) continue
            val lost = event.oldLife - event.newLife
            if (lost <= 0) continue
            if (event.reason == LifeChangeReason.DAMAGE) {
                val totals = damage ?: mutableMapOf<EntityId, Int>().also { damage = it; occurrences.add(it) }
                totals[event.playerId] = (totals[event.playerId] ?: 0) + lost
                continue
            }
            val current = run?.takeUnless { event.playerId in it }
                ?: mutableMapOf<EntityId, Int>().also { run = it; occurrences.add(it) }
            current[event.playerId] = lost
        }
        return occurrences
    }

    /**
     * Detect "whenever you untap one or more permanents during your untap step" batching triggers
     * (`UntapEvent(batch = true)`, ANY binding — The Millennium Calendar). The untap step untaps all
     * of a player's permanents at once, emitting several [UntappedEvent]s in one batch; this fires
     * the trigger **once** for that batch, not once per permanent (the over-count the per-event path
     * — which skips batch untaps — would produce). The matching untapped permanents are exposed as
     * `capturedEntityIds` (seeded into the resolving ability's pipeline under
     * `PipelineState.TRIGGER_CAPTURED_COLLECTION`) so a "put that many counters" payoff reads the
     * count via `DynamicAmount.DistinctEntitiesInCollections(TRIGGER_CAPTURED_COLLECTION)`.
     *
     * The "during your untap step" restriction is enforced here rather than as a `triggerRestriction`:
     * the untap step advances straight to upkeep (no priority) — or to the draw step, when the upkeep
     * is skipped — so by the time these events reach detection `state.step` has moved on and an
     * `IsInStep(UNTAP)` intervening-if would read false. The reliable "these untaps are the untap
     * step's turn-based action" signal is instead that they precede that next step's
     * `StepChangedEvent` in the same event batch — or, on the `MAY_NOT_UNTAP` keep-tapped decision
     * resume, `state.step` still being `UNTAP`. "Your" scopes to the trigger controller being the active
     * player whose untap step just ran (so an opponent-turn Seedborn Muse untap of your permanents
     * does not fire it), and a later upkeep-triggered untap resolves in its own batch (no
     * `StepChangedEvent` after it) so it is correctly excluded.
     */
    private fun detectUntapBatchTriggers(
        state: GameState,
        events: List<EngineGameEvent>,
        triggers: MutableList<PendingTrigger>,
        index: TriggerIndex
    ) {
        // "during your untap step": only the untap step's turn-based untap fires this trigger — not
        // instant-speed untaps, nor an opponent-turn Seedborn Muse untap of your permanents. The
        // untap step grants no priority and advances straight to upkeep without its own priority
        // point, so in the normal flow these UntappedEvents reach detection once the step is already
        // UPKEEP — or DRAW, when the upkeep is skipped (Gibbering Descent) — bundled in the same event
        // batch ahead of the StepChangedEvent entering that step. The rare MAY_NOT_UNTAP keep-tapped
        // decision instead resumes and detects them while the step is still UNTAP. Either signal marks
        // the beginning-of-turn untap; an untap made during the upkeep or draw step itself follows its
        // StepChangedEvent or resolves in its own batch, and is excluded.
        val untapStepEvents = if (state.step == Step.UNTAP) events else events.take(
            events.indexOfFirst {
                it is StepChangedEvent && (it.newStep == Step.UPKEEP || it.newStep == Step.DRAW)
            }.coerceAtLeast(0)
        )
        val untappedIds = untapStepEvents.filterIsInstance<UntappedEvent>().map { it.entityId }
        if (untappedIds.isEmpty()) return
        val activePlayer = state.activePlayerId ?: return

        for (entry in index.getEntitiesForCategory(TriggerCategory.UNTAPPED)) {
            // "your untap step" — the observer must be on the active team whose untap step just ran
            // (both heads untap in a shared team turn, CR 805.4).
            if (!state.isActiveTurnFor(entry.controllerId)) continue
            for (ability in entry.abilities) {
                val trigger = ability.trigger
                if (trigger !is EventPattern.UntapEvent || !trigger.batch) continue
                // Batch untap triggers are "one or more … become untapped" observers (ANY binding).
                if (ability.binding != TriggerBinding.ANY) continue

                val filter = trigger.filter
                val matched = if (filter == null) {
                    untappedIds
                } else {
                    val predicateContext = com.wingedsheep.engine.handlers.PredicateContext(
                        controllerId = entry.controllerId,
                        sourceId = entry.entityId
                    )
                    untappedIds.filter { untappedId ->
                        predicateEvaluator.matches(
                            state, state.projectedState, untappedId, filter, predicateContext
                        )
                    }
                }
                if (matched.isEmpty()) continue

                // Fire once for the whole batch; expose the untapped permanents as the captured
                // collection so "put that many counters" can count them (CR 603.2c). Bind the first
                // matching permanent as the triggering entity for any "it" referent.
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = entry.entityId,
                        sourceName = entry.cardComponent.name,
                        controllerId = entry.controllerId,
                        triggerContext = TriggerContext(
                            triggeringEntityId = matched.first(),
                            capturedEntityIds = matched
                        )
                    )
                )
            }
        }
    }

    /**
     * Detect "whenever you put one or more counters on one or more [permanents]" batching triggers
     * (`CountersPlacedEvent(batch = true)` — Invisible Woman, Sue Storm).
     *
     * One effect that puts counters on several permanents emits one [CountersAddedEvent] per
     * recipient, and a placement of several counters on one permanent emits a single event with
     * `amount > 1`. CR 603.2c makes both of those *one* occurrence of the trigger event for a batch
     * template, so this fires the ability **once** for the whole detection pass — the over-count the
     * per-event path (which skips batch placements) would produce for the multi-recipient case.
     *
     * Every axis of the pattern *narrows* the batch rather than discarding it, mirroring
     * [detectTapBatchTriggers]: a batch that also placed counters of another type, by another
     * player, or on non-matching permanents still fires, once, on its matching placements alone.
     * The narrowing itself is [TriggerMatcher.matchesCountersPlacedAxes] — the same function the
     * per-permanent path uses, so the two multiplicities can never disagree about which placements
     * count (the shape [DamageTriggerDetector.detectDamageObserverBatchTriggers] uses).
     *
     * A permanent that can't have counters put on it (`ProjectedState.canReceiveCounters`, all kinds
     * or the placed kind) stays out of the batch: every placing executor runs the placement through
     * `ReplacementEffectUtils.applyCounterPlacementModifiers`, which refuses a prohibited placement,
     * and emits nothing for a placement that came to zero.
     *
     * Separate resolutions are separate detection passes and so separate batches: two effects each
     * placing counters in the same turn fire the trigger twice.
     */
    private fun detectCountersPlacedBatchTriggers(
        state: GameState,
        events: List<EngineGameEvent>,
        triggers: MutableList<PendingTrigger>,
        index: TriggerIndex
    ) {
        val counterEvents = events.filterIsInstance<CountersAddedEvent>()
        if (counterEvents.isEmpty()) return

        for (entry in index.getEntitiesForCategory(TriggerCategory.COUNTERS_ADDED)) {
            for (ability in entry.abilities) {
                val trigger = ability.trigger
                if (trigger !is EventPattern.CountersPlacedEvent || !trigger.batch) continue

                // "one or more **other** …" excludes counters that landed on the source itself;
                // SELF is the degenerate single-permanent batch ("counters put on this"). Unlike
                // the ANY-only tap/untap batch passes, all three bindings are supported here.
                val matched = counterEvents.filter { event ->
                    matcher.matchesCountersPlacedAxes(
                        trigger, event, ability.binding, entry.entityId, entry.controllerId, state
                    )
                }
                if (matched.isEmpty()) continue

                // Fire once for the whole batch; bind the first matching recipient as the triggering
                // entity so any "it" payoff has a referent (CR 603.2c), and expose the recipients as
                // the captured collection so a "for each of those creatures" payoff can count them
                // (as [detectUntapBatchTriggers] does). `counterCount` is the batch total — the
                // per-event path reports the counters of its single placement, so the batch's
                // analogue is the counters of all the placements it collapsed.
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = entry.entityId,
                        sourceName = entry.cardComponent.name,
                        controllerId = entry.controllerId,
                        triggerContext = TriggerContext(
                            triggeringEntityId = matched.first().entityId,
                            capturedEntityIds = matched.map { it.entityId }.distinct(),
                            counterCount = matched.sumOf { it.amount }
                        )
                    )
                )
            }
        }
    }

    /**
     * Damage triggers fire once per damage *event* (CR 603.2c). A combat damage step deals all of
     * its damage simultaneously (CR 510.2), and so does one noncombat damage instruction ("2
     * damage to any target and 3 damage to itself"); the engine emits one [DamageDealtEvent] per
     * source and recipient, all but the first marked [DamageDealtEvent.continuesInstruction], so
     * [damageInstruction] — the running count of events that don't continue one — names the event.
     * A trigger this batch already raised for the same ability and damage event takes the new
     * damage into its total instead of firing again. Returns the triggers still to add.
     *
     * What one ability counts as "the same" follows its wording:
     * - "whenever this is dealt damage" ([EventPattern.DamageReceivedEvent] with no `source`): once
     *   per recipient. Two blockers hitting Fungusaur are one +1/+1 counter, and Boros Reckoner's
     *   "that much damage" is the total.
     * - "whenever a source deals damage to this" (`source` set): once per source and recipient
     *   (Nested Ghoul's ruling).
     * - "whenever this deals [combat] damage" with no recipient restriction
     *   ([EventPattern.DealsDamageEvent] with [Recipient.Any]): once per source, however many
     *   recipients it hits — trample, several blockers (Vessel of the All-Consuming's and Umezawa's
     *   Jitte's rulings), or both halves of one sentence (Blaze Commando's ruling: once per "deals").
     * - "whenever this deals damage to a player / to a creature": once per source and recipient,
     *   since its effect may name the damaged one.
     * - the source-side batch spelling ([EventPattern.DealsDamageEvent.batch], "deals damage to one
     *   or more creatures"): once for every matching damage event of the batch.
     *
     * Counter placements fold per *recipient*: "whenever one or more counters are put on a
     * permanent/player" triggers once for each, with `counterCount` ("that many") the sum. The
     * engine emits one [CountersAddedEvent] per counter kind (proliferate) and per damage source
     * (toxic), but All Will Be One's ruling makes toxic creatures dealing combat damage to one
     * player at once a single event. Batch patterns are already once per pass, and per-counter ones
     * never fold (see [expandPerCounterTriggers]).
     *
     * The same ability can be on one source more than once — Strength of Will resolved twice, two
     * copies of an Aura or lord — and each instance triggers by itself (CR 113.2c). Those instances
     * share an ability id, so each is told apart by its position among the event's equal triggers:
     * the second instance's trigger folds only into the second instance's.
     */
    private fun foldSimultaneousEvents(
        state: GameState,
        detected: List<PendingTrigger>,
        event: EngineGameEvent,
        triggers: MutableList<PendingTrigger>,
        slots: MutableMap<List<Any?>, Int>,
        damageInstruction: Int
    ): List<PendingTrigger> {
        if (detected.isEmpty() || (event !is DamageDealtEvent && event !is CountersAddedEvent &&
                event !is PhasedOutEvent && event !is CreatureFoughtEvent &&
                event !is ZoneChangeEvent)) return detected
        val kept = mutableListOf<PendingTrigger>()
        val instancesSeen = mutableMapOf<List<Any?>, Int>()
        for (pending in detected) {
            val foldsBy = simultaneousFoldKey(state, pending, event, damageInstruction)
            if (foldsBy == null) {
                kept.add(pending)
                continue
            }
            val instance = instancesSeen.merge(foldsBy, 1, Int::plus)
            val key = foldsBy + instance
            val slot = slots[key]
            if (slot == null) {
                // The caller appends `kept` to `triggers` in order, so this is its final slot.
                slots[key] = triggers.size + kept.size
                kept.add(pending)
                continue
            }
            if (event is PhasedOutEvent || event is CreatureFoughtEvent || event is ZoneChangeEvent) continue
            val first = triggers[slot]
            val ctx = first.triggerContext
            triggers[slot] = first.copy(triggerContext = if (event is DamageDealtEvent) ctx.copy(
                damageAmount = (ctx.damageAmount ?: 0) + event.amount,
                excessDamageAmount = ((ctx.excessDamageAmount ?: 0) + event.excessAmount).takeIf { it > 0 }
            ) else ctx.copy(
                counterCount = (ctx.counterCount ?: 0) + (pending.triggerContext.counterCount ?: 0),
                placedCounters = ctx.placedCounters.toMutableMap().apply {
                    pending.triggerContext.placedCounters.forEach { (type, count) -> merge(type, count, Int::plus) }
                },
            ))
        }
        return kept
    }

    /** What [foldSimultaneousEvents] folds [pending] by, or null when each [event] is its own trigger. */
    private fun simultaneousFoldKey(
        state: GameState, pending: PendingTrigger, event: EngineGameEvent, damageInstruction: Int
    ): List<Any?>? {
        val trigger = pending.ability.trigger
        return when {
            event is ZoneChangeEvent && trigger is EventPattern.ZoneChangeEvent && trigger.batch ->
                listOf(pending.sourceId, pending.ability.id, pending.granterId, event.toZone, event.ownerId)
            event is CreatureFoughtEvent -> {
                val atom = matcher.matchedAtom(
                    trigger, pending.ability.binding, event, pending.sourceId, pending.controllerId, state
                )
                if (atom is EventPattern.FoughtEvent && atom.batch)
                    listOf(pending.sourceId, pending.ability.id, pending.granterId, damageInstruction, "fight")
                else null
            }
            event is PhasedOutEvent && trigger == EventPattern.PhasesOutEvent &&
                pending.ability.binding != TriggerBinding.SELF ->
                listOf(pending.sourceId, pending.ability.id, pending.granterId, "phase-out")
            event is CountersAddedEvent ->
                if (trigger is EventPattern.CountersPlacedEvent && !trigger.batch && !trigger.perCounter)
                    listOf(pending.sourceId, pending.ability.id, pending.granterId, pending.triggerContext.triggeringEntityId)
                else null
            event !is DamageDealtEvent -> null
            trigger is EventPattern.DamageReceivedEvent ->
                listOf(pending.sourceId, pending.ability.id, pending.granterId, damageInstruction, event.targetId,
                    event.sourceId.takeIf { trigger.source != null })
            trigger is EventPattern.DealsDamageEvent -> when {
                // "Whenever this deals damage to one or more creatures" (Briarbridge Patrol): the
                // source-side batch fires once for the whole batch, combat or not, however many
                // matching recipients it hit (CR 603.2c). The observer (ANY) batch never comes
                // through here — the per-event path skips it for detectDamageObserverBatchTriggers.
                trigger.batch ->
                    listOf(pending.sourceId, pending.ability.id, pending.granterId, "batch-dealt-by", event.sourceId)
                // "Whenever you're dealt damage" counts the player once per simultaneous
                // instruction (CR 603.2c). Wording naming a source still fires per source.
                pending.ability.binding == TriggerBinding.ANY && trigger.recipient == Recipient.You &&
                    trigger.sourceFilter == null && trigger.requires.isEmpty() && !trigger.requireExcess && trigger.exactAmount == null ->
                    listOf(pending.sourceId, pending.ability.id, pending.granterId, damageInstruction, "received", event.targetId)
                // Only the unrestricted spelling folds across recipients; "a permanent or player"
                // (Recipient.PermanentOrPlayer) reaches the same ones but stays per recipient (Ghyrson Starn).
                else ->
                    listOf(pending.sourceId, pending.ability.id, pending.granterId, damageInstruction, "dealt-by", event.sourceId,
                        event.targetId.takeIf { trigger.recipient != Recipient.Any })
            }
            else -> null
        }
    }

    /**
     * Replace each per-counter ([EventPattern.CountersPlacedEvent.perCounter],
     * [EventPattern.CountersRemovedEvent.perCounter]) trigger with one copy per counter its
     * permanent received or lost, each carrying a `counterCount` of 1.
     */
    private fun expandPerCounterTriggers(triggers: MutableList<PendingTrigger>) {
        if (triggers.none { isPerCounterTrigger(it) }) return
        val expanded = mutableListOf<PendingTrigger>()
        for (pending in triggers) {
            if (!isPerCounterTrigger(pending)) {
                expanded.add(pending)
                continue
            }
            val count = pending.triggerContext.counterCount ?: 1
            val single = pending.copy(triggerContext = pending.triggerContext.copy(counterCount = 1))
            repeat(count) { expanded.add(single) }
        }
        triggers.clear()
        triggers.addAll(expanded)
    }

    private fun isPerCounterTrigger(pending: PendingTrigger): Boolean {
        val trigger = pending.ability.trigger
        return (trigger is EventPattern.CountersPlacedEvent && trigger.perCounter) ||
            (trigger is EventPattern.CountersRemovedEvent && trigger.perCounter)
    }

    /**
     * Whether a sacrificed permanent matched [filter] as it last existed on the battlefield
     * (CR 603.10a look-back): its battlefield-exit snapshot when the move recorded one, which also
     * covers a token that has already ceased to exist (CR 704.5d); otherwise the card where it is now.
     */
    private fun sacrificedPermanentMatchesFilter(
        state: GameState,
        permanentId: EntityId,
        filter: GameObjectFilter,
        lastKnown: EntitySnapshot?,
        context: PredicateContext
    ): Boolean {
        if (filter == GameObjectFilter.Any) return true
        if (lastKnown != null) return predicateEvaluator.matchesSnapshot(state, lastKnown, filter, context)
        if (state.getEntity(permanentId) == null) return false
        return predicateEvaluator.matches(state, state.projectedState, permanentId, filter, context)
    }

    /**
     * Detect "whenever one or more [creatures] you control deal combat damage to a player"
     * batching triggers. Groups all combat damage-to-player events and fires matching
     * triggers at most once per observer, regardless of how many creatures connected.
     *
     * A **face-down** attacker counts. It is a creature (a 2/2 with no name, no subtypes, no
     * colors and mana value 0 — CR 708.2), so it satisfies an unfiltered "creatures you control"
     * batch trigger, and the filtered variants are decided by [predicateEvaluator] alone: that
     * evaluator masks every printed characteristic behind `isFaceDown`, name included, so a
     * "Bird you control"-style filter still excludes it without a separate guard here. This used
     * to carry a blanket `FaceDownComponent` skip, which pre-dated the masking and silently made
     * unfiltered batch triggers (Kastral, the Windcrested; Yarus, Roar of the Old Gods) miss
     * whenever a morphed, manifested, disguised or cloaked creature connected.
     */
    /**
     * Whether a combat-damage source is a creature matching [filter]: read live while it is on the
     * battlefield, or from [lastKnown] — its snapshot at the instant it dealt the damage — once the
     * same combat damage has killed it (CR 603.10).
     */
    private fun combatDamageSourceMatches(
        state: GameState,
        projected: ProjectedState,
        sourceId: EntityId,
        lastKnown: EntitySnapshot?,
        filter: GameObjectFilter,
        context: PredicateContext
    ): Boolean {
        if (lastKnown != null) {
            if (lastKnown.typeLine?.isCreature != true) return false
            return predicateEvaluator.matchesSnapshot(state, lastKnown, filter, context)
        }
        val sourceContainer = state.getEntity(sourceId) ?: return false
        sourceContainer.get<CardComponent>() ?: return false
        if (!projected.isCreature(sourceId)) return false
        return predicateEvaluator.matches(state, projected, sourceId, filter, context)
    }

    /**
     * The controller of the planeswalker a combat [event] was dealt to, when it was dealt the
     * damage: read live while it is still on the battlefield, or from the recipient's last-known
     * snapshot once the same damage destroyed it. Null when the recipient isn't a planeswalker.
     */
    private fun combatDamagedPlaneswalkerController(
        state: GameState,
        projected: ProjectedState,
        event: DamageDealtEvent
    ): EntityId? {
        val targetId = event.targetId
        if (targetId in state.getBattlefield()) {
            return if (projected.isPlaneswalker(targetId)) projected.getController(targetId) else null
        }
        val lastKnown = event.targetLastKnown ?: return null
        return if (lastKnown.typeLine?.cardTypes?.contains(CardType.PLANESWALKER) == true) {
            lastKnown.controllerId
        } else {
            null
        }
    }

    private fun detectCombatDamageBatchTriggers(
        state: GameState,
        events: List<EngineGameEvent>,
        triggers: MutableList<PendingTrigger>,
        projected: ProjectedState,
        index: TriggerIndex
    ) {
        // Collect all combat damage-to-player events, grouped by the controller of the damage
        // source (offensive batch) and, separately, by the damaged player (defensive batch).
        // Damage to a battle is collected alongside, flagged, for the "to a player or battle"
        // variant only; every other batch here is about players.
        //
        // A source still on the battlefield is read live. One that died to the same combat damage
        // (a trampler that traded with its blocker) is already in the graveyard — or, as a token,
        // gone — by the time detection runs, so it is read from the event's last-known snapshot
        // instead (CR 603.10): it still dealt the damage, and its controller then is the one
        // whose "creatures you control" batch it joins.
        data class CombatDamageInfo(
            val sourceId: EntityId,
            val targetPlayerId: EntityId,
            val toBattle: Boolean = false,
            val lastKnown: EntitySnapshot? = null,
            /** The source's controller when it dealt the damage (live, or last-known). */
            val sourceControllerId: EntityId,
            val amount: Int,
        )
        val combatDamageByController = mutableMapOf<EntityId, MutableList<CombatDamageInfo>>()
        val combatDamageByDamagedPlayer = mutableMapOf<EntityId, MutableList<CombatDamageInfo>>()
        // Combat damage dealt to planeswalkers, keyed by the planeswalker's controller when it was
        // dealt the damage (live, or last-known if the same damage destroyed it) — the
        // "… to you or a planeswalker you control" recipients. `targetPlayerId` holds the planeswalker.
        val combatDamageToPlaneswalkersByController = mutableMapOf<EntityId, MutableList<CombatDamageInfo>>()
        for (event in events) {
            if (event !is DamageDealtEvent || !event.isCombatDamage || event.sourceId == null) continue
            val toPlayer = event.targetId in state.turnOrder
            val onBattlefield = event.sourceId in state.getBattlefield()
            val lastKnown = if (onBattlefield) null else event.sourceLastKnown
            val controller = if (onBattlefield) {
                projected.getController(event.sourceId)
            } else {
                lastKnown?.controllerId
            } ?: continue
            if (!toPlayer) {
                val planeswalkerController = combatDamagedPlaneswalkerController(state, projected, event)
                if (planeswalkerController != null) {
                    combatDamageToPlaneswalkersByController.getOrPut(planeswalkerController) { mutableListOf() }.add(
                        CombatDamageInfo(
                            event.sourceId, event.targetId, lastKnown = lastKnown,
                            sourceControllerId = controller, amount = event.amount
                        )
                    )
                }
            }
            // Read the recipient's snapshot: a battle the same damage defeated is already gone
            // (combat-damage SBAs run before detection), but it was still dealt the damage.
            if (!toPlayer && event.targetLastKnown?.typeLine?.isBattle != true) continue
            val info = CombatDamageInfo(
                event.sourceId, event.targetId, toBattle = !toPlayer, lastKnown = lastKnown,
                sourceControllerId = controller, amount = event.amount
            )
            combatDamageByController.getOrPut(controller) { mutableListOf() }.add(info)
            if (toPlayer) combatDamageByDamagedPlayer.getOrPut(event.targetId) { mutableListOf() }.add(info)
        }
        if (combatDamageByController.isEmpty() && combatDamageToPlaneswalkersByController.isEmpty()) return

        // A card's graveyard-functioning ability triggers only if the card was already in the
        // graveyard when the combat damage was dealt (Vengeful Pharaoh's ruling). A creature killed
        // by that damage reaches the graveyard through the state-based actions that follow it, and
        // their zone change rides in this same event batch — so a card that arrived in it is skipped.
        val arrivedInGraveyard: Set<EntityId> = events.asSequence()
            .filterIsInstance<ZoneChangeEvent>()
            .filter { it.toZone == Zone.GRAVEYARD }
            .map { it.entityId }
            .toSet()

        fun detect(ability: TriggeredAbility, sourceId: EntityId, sourceName: String, controllerId: EntityId) {
            val trigger = ability.trigger

            // Defensive variant: "one or more creatures deal combat damage to you" — group by
            // the damaged player (the observer's controller) instead of the source controller.
            if (trigger is EventPattern.OneOrMoreDealCombatDamageToYouEvent) {
                // "… to you or a planeswalker you control": one firing per damaged planeswalker
                // you control, beside the firing for you below.
                if (trigger.orPlaneswalkersYouControl) {
                    val toPlaneswalkers = combatDamageToPlaneswalkersByController[controllerId].orEmpty()
                    for ((planeswalkerId, infos) in toPlaneswalkers.groupBy { it.targetPlayerId }) {
                        val matching = infos.filter { info ->
                            combatDamageSourceMatches(
                                state, projected, info.sourceId, info.lastKnown, trigger.sourceFilter,
                                PredicateContext(controllerId = controllerId, sourceId = sourceId)
                            )
                        }
                        if (matching.isEmpty()) continue
                        triggers.add(
                            PendingTrigger(
                                ability = ability,
                                sourceId = sourceId,
                                sourceName = sourceName,
                                controllerId = controllerId,
                                triggerContext = TriggerContext(
                                    triggeringEntityId = matching.first().sourceId,
                                    damageRecipientId = planeswalkerId,
                                    capturedEntityIds = matching.map { it.sourceId }.distinct(),
                                    damageAmount = matching.sumOf { it.amount }
                                )
                            )
                        )
                    }
                }
                val damageEvents = combatDamageByDamagedPlayer[controllerId] ?: return
                // "… creatures an opponent controls deal combat damage to you, that opponent …":
                // one trigger per player controlling matching sources that hit you, binding that
                // player. The filter is read relative to the trigger's controller, so an
                // "opponent controls" filter compares each source's (live or last-known)
                // controller against you.
                if (trigger.perSourceController) {
                    val matching = damageEvents.filter { info ->
                        combatDamageSourceMatches(
                            state, projected, info.sourceId, info.lastKnown, trigger.sourceFilter,
                            PredicateContext(controllerId = controllerId, sourceId = sourceId)
                        )
                    }
                    for ((sourceController, infos) in matching.groupBy { it.sourceControllerId }) {
                        triggers.add(
                            PendingTrigger(
                                ability = ability,
                                sourceId = sourceId,
                                sourceName = sourceName,
                                controllerId = controllerId,
                                triggerContext = TriggerContext(
                                    triggeringEntityId = infos.first().sourceId,
                                    triggeringPlayerId = sourceController,
                                    capturedEntityIds = infos.map { it.sourceId }.distinct()
                                )
                            )
                        )
                    }
                    return
                }
                val firstMatchingInfo = damageEvents.firstOrNull { info ->
                    combatDamageSourceMatches(
                        state, projected, info.sourceId, info.lastKnown, trigger.sourceFilter,
                        PredicateContext(controllerId = controllerId, sourceId = sourceId)
                    )
                }
                if (firstMatchingInfo != null) {
                    triggers.add(
                        PendingTrigger(
                            ability = ability,
                            sourceId = sourceId,
                            sourceName = sourceName,
                            controllerId = controllerId,
                            triggerContext = TriggerContext(triggeringEntityId = firstMatchingInfo.sourceId)
                        )
                    )
                }
                return
            }

            // "One or more of your opponents are dealt combat damage" — keyed on the damaged
            // players, any source: one trigger per batch however many opponents were hit.
            if (trigger is EventPattern.OpponentsDealtCombatDamageEvent) {
                val hit = combatDamageByDamagedPlayer.entries
                    .firstOrNull { (playerId, _) -> state.isOpponentOf(playerId, controllerId) }
                    ?: return
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = sourceId,
                        sourceName = sourceName,
                        controllerId = controllerId,
                        triggerContext = TriggerContext(
                            triggeringEntityId = hit.value.first().sourceId,
                            triggeringPlayerId = hit.key
                        )
                    )
                )
                return
            }

            if (trigger !is EventPattern.OneOrMoreDealCombatDamageToPlayerEvent) return

            val damageEvents = if (trigger.anyController) {
                combatDamageByController.values.flatten()
            } else combatDamageByController[controllerId] ?: return

            // Find every matching damage event. Damage events are already grouped by source
            // controller and matched to observers with the same controller, so "you control"
            // is satisfied; we still run the full filter via the canonical evaluator so state
            // predicates (e.g. +1/+1 counters) and any other card/controller predicates are
            // honored — not just the handful of card predicates handled inline.
            val matchingInfos = damageEvents.filter { info ->
                if (info.toBattle && !trigger.orBattle) return@filter false
                if (trigger.toOpponents && !state.isOpponentOf(info.targetPlayerId, controllerId)) return@filter false
                combatDamageSourceMatches(
                    state, projected, info.sourceId, info.lastKnown, trigger.sourceFilter,
                    PredicateContext(controllerId = controllerId, sourceId = sourceId)
                )
            }

            // "… to one or more players": a single trigger for the whole batch, whoever was hit,
            // capturing every matching source. There is no single damaged player to bind; the
            // players hit are recorded instead ("the number of opponents dealt damage this way").
            if (trigger.toOneOrMorePlayers) {
                if (matchingInfos.isEmpty()) return
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = sourceId,
                        sourceName = sourceName,
                        controllerId = controllerId,
                        triggerContext = TriggerContext(
                            triggeringEntityId = matchingInfos.first().sourceId,
                            capturedEntityIds = matchingInfos.map { it.sourceId }.distinct(),
                            damagedPlayerIds = matchingInfos.filterNot { it.toBattle }.map { it.targetPlayerId }.distinct(),
                            damageAmount = matchingInfos.sumOf { it.amount }
                        )
                    )
                )
                return
            }

            // "deal combat damage to a player" batches per damaged player: the ability
            // triggers once for each player dealt combat damage by one or more matching
            // creatures (multiple matching creatures hitting the same player still fire a
            // single trigger). `triggeringPlayerId` is set to the damaged player so effects
            // can reference "that player" (Vaan, Street Thief); `triggeringEntityId` is an
            // arbitrary matching source for that player — batch triggers don't dispatch
            // per source, so cards needing per-source dispatch use a singular trigger event.
            // The "or battle" variant also fires once per battle hit (no triggering player).
            // Either way the matching sources that hit that recipient are captured, so a
            // payoff can act on "those creatures" (Zurgo and Ojutai). The damage those sources
            // dealt that recipient in this step is summed into `damageAmount` — "that damage"
            // (Broodcaller Scourge).
            for ((recipientId, infos) in matchingInfos.groupBy { it.targetPlayerId }) {
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = sourceId,
                        sourceName = sourceName,
                        controllerId = controllerId,
                        triggerContext = TriggerContext(
                            triggeringEntityId = infos.first().sourceId,
                            triggeringPlayerId = recipientId.takeUnless { infos.first().toBattle },
                            capturedEntityIds = infos.map { it.sourceId }.distinct(),
                            damageAmount = infos.sumOf { it.amount }
                        )
                    )
                )
            }
        }

        for (entry in index.getEntitiesForCategory(TriggerCategory.COMBAT_DAMAGE_BATCH)) {
            if (entry.entityId in arrivedInGraveyard &&
                state.getZone(entry.controllerId, Zone.GRAVEYARD).contains(entry.entityId)
            ) continue
            for (ability in entry.abilities) {
                detect(ability, entry.entityId, entry.cardComponent.name, entry.controllerId)
            }
        }
        // A global ability (a planeswalker emblem's "whenever an opponent is dealt combat damage by
        // one or more creatures you control", Lolth, Spider Queen) sits on no permanent, so it is
        // outside the trigger index and joins the same batches here.
        for (global in state.globalGrantedTriggeredAbilities) {
            detect(global.ability, global.sourceId, global.sourceName, global.controllerId)
        }
    }

    /**
     * Detect "whenever one or more creatures you control leave the battlefield without dying"
     * batching triggers. Groups departures, optionally including deaths, and fires
     * matching triggers at most once per observer, regardless of how many creatures left.
     */
    private fun detectLeaveBattlefieldWithoutDyingBatchTriggers(
        state: GameState,
        events: List<EngineGameEvent>,
        triggers: MutableList<PendingTrigger>,
        index: TriggerIndex
    ) {
        // Use the pre-departure controller and characteristics, including tokens that ceased to exist.
        val leavesByController = events.filterIsInstance<ZoneChangeEvent>()
            .filter { it.isBattlefieldDeparture }
            .groupBy { it.lastKnown?.controllerId ?: it.ownerId }
        if (leavesByController.isEmpty()) return

        fun observe(sourceId: EntityId, sourceName: String, controllerId: EntityId, abilities: List<TriggeredAbility>) {
            val controllerLeaves = leavesByController[controllerId] ?: return
            for (ability in abilities) {
                val trigger = ability.trigger as? EventPattern.LeaveBattlefieldWithoutDyingEvent ?: continue
                val hasMatch = controllerLeaves.any { event ->
                    if (trigger.excludeSelf && event.entityId == sourceId) return@any false
                    if (!trigger.includeDeaths && event.toZone == Zone.GRAVEYARD) return@any false
                    val typeLine = event.lastKnown?.typeLine
                        ?: state.getEntity(event.entityId)?.get<CardComponent>()?.typeLine
                        ?: return@any false
                    trigger.filter.cardPredicates.all { predicate ->
                        when (predicate) {
                            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsCreature -> typeLine.isCreature
                            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsPermanent -> typeLine.isPermanent
                            is com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasSubtype -> typeLine.hasSubtype(predicate.subtype)
                            else -> true
                        }
                    }
                }

                if (hasMatch) {
                    triggers.add(
                        PendingTrigger(
                            ability = ability,
                            sourceId = sourceId,
                            sourceName = sourceName,
                            controllerId = controllerId,
                            triggerContext = TriggerContext()
                        )
                    )
                }
            }
        }

        for (entry in index.getEntitiesForCategory(TriggerCategory.LEAVE_WITHOUT_DYING)) {
            observe(entry.entityId, entry.cardComponent.name, entry.controllerId, entry.abilities)
        }
        // CR 603.10a — a departing source sees its own batch using last-known abilities.
        for ((controller, departures) in leavesByController) {
            for (event in departures) {
                if (event.entityId in state.getBattlefield()) continue
                val definitionId = event.lastKnown?.cardDefinitionId
                    ?: state.getEntity(event.entityId)?.get<CardComponent>()?.cardDefinitionId ?: continue
                val abilities = abilityResolver.getDepartedTriggeredAbilities(event, definitionId, state, index.statics)
                observe(event.entityId, event.entityName, controller, abilities)
            }
        }
    }

    private data class CreatureDeathInfo(
        val entityId: EntityId,
        /** The battlefield→graveyard move itself — its LKI snapshot answers the trigger's filter. */
        val event: ZoneChangeEvent,
        /** Power the instant the permanent left the battlefield (CR 603.10 LKI), for batch power sums. */
        val lastKnownPower: Int? = null
    )

    /**
     * Detect "whenever one or more [other] creatures you control die" batching triggers
     * (e.g., Vengeful Townsfolk).
     *
     * Groups battlefield→graveyard zone changes by each dying creature's last-known controller
     * and fires the trigger at most once per qualifying controller, regardless of how many
     * creatures died simultaneously. This is the once-per-batch shape a per-creature death
     * trigger (one [ZoneChangeEvent] each) cannot express — a board wipe killing five of a
     * player's creatures fires this once, not five times.
     *
     * Controller is read from [ZoneChangeEvent.lastKnownController] (falling back to owner),
     * since the creature has already left the battlefield. The creature's type line comes from
     * [ZoneChangeEvent.lastKnownTypeLine] so it survives the 704.5s token cleanup that can remove
     * a dead token from the graveyard in the same pass.
     *
     * Two source populations are considered: permanents that survived the batch (taken from the
     * post-batch battlefield index) and — for Rule 603.10 "look back in time" — a source that
     * itself died in this same batch, recovered from its last-known card definition since it is no
     * longer on the battlefield (mirrors [DeathAndLeaveTriggerDetector.detectSimultaneousDepartureTriggers]).
     */
    private fun detectCreaturesDiedBatchTriggers(
        state: GameState,
        events: List<EngineGameEvent>,
        triggers: MutableList<PendingTrigger>,
        index: TriggerIndex
    ) {
        // Collect every permanent put into a graveyard from the battlefield, grouped by last-known
        // controller. Not only creatures: the trigger's filter decides which types count, so
        // "one or more artifacts and/or creatures you control are put into a graveyard from the
        // battlefield" (Seer of Stolen Sight) sees a dying noncreature artifact token.
        val deathsByController = mutableMapOf<EntityId, MutableList<CreatureDeathInfo>>()
        for (event in events) {
            if (event !is ZoneChangeEvent) continue
            if (!event.isBattlefieldDeparture || event.toZone != Zone.GRAVEYARD) continue
            val controllerId = event.lastKnown?.controllerId ?: event.ownerId
            deathsByController.getOrPut(controllerId) { mutableListOf() }
                .add(
                    CreatureDeathInfo(
                        entityId = event.entityId,
                        event = event,
                        lastKnownPower = event.lastKnown?.power
                    )
                )
        }
        if (deathsByController.isEmpty()) return

        // (1) Sources that survived the batch — taken from the (post-batch) battlefield index.
        for (entry in index.getEntitiesForCategory(TriggerCategory.CREATURES_DIED_BATCH)) {
            for (ability in entry.abilities) {
                fireCreaturesDiedBatchTrigger(
                    state = state,
                    ability = ability,
                    sourceId = entry.entityId,
                    sourceName = entry.cardComponent.name,
                    controllerId = entry.controllerId,
                    deathsByController = deathsByController,
                    triggers = triggers
                )
            }
        }

        // (2) Rule 603.10 "look back in time": a source that itself died in this same batch must
        // still see the *other* creatures that died alongside it. The index is built from the
        // current (post-batch) battlefield, so such a source is absent from it — recover its
        // abilities from its last-known card definition, exactly as detectSimultaneousDepartureTriggers
        // does for the per-creature path. (For Vengeful Townsfolk the on-self +1/+1 is a harmless
        // no-op once it is in the graveyard, but a non-self payoff — draw a card, make a token,
        // deal damage — would otherwise be silently dropped on a board wipe that also kills it.)
        for (event in events) {
            if (event !is ZoneChangeEvent) continue
            if (!event.isBattlefieldDeparture || event.toZone != Zone.GRAVEYARD) continue
            // Still on the battlefield → already covered by the index path above.
            if (event.entityId in state.getBattlefield()) continue
            val container = state.getEntity(event.entityId)
            val cardDefId = event.lastKnown?.cardDefinitionId
                ?: container?.get<CardComponent>()?.cardDefinitionId ?: continue
            val controllerId = event.lastKnown?.controllerId ?: event.ownerId
            val sourceName = container?.get<CardComponent>()?.name ?: event.entityName
            for (ability in abilityResolver.getDepartedTriggeredAbilities(event, cardDefId, state, index.statics)) {
                if (ability.trigger !is EventPattern.CreaturesYouControlDiedEvent) continue
                fireCreaturesDiedBatchTrigger(
                    state = state,
                    ability = ability,
                    sourceId = event.entityId,
                    sourceName = sourceName,
                    controllerId = controllerId,
                    deathsByController = deathsByController,
                    triggers = triggers
                )
            }
        }
    }

    /**
     * Evaluate a single batched "whenever one or more [filtered] creatures die" ability against
     * the batch of deaths grouped by controller, firing it at most once. Shared by the
     * surviving-source (battlefield index) and dead-source (Rule 603.10 look-back) paths.
     *
     * The filter's controller predicate scopes which players' creature deaths count, mirroring the
     * enter-batch trigger: no predicate (or `ControlledByYou`) means "creatures you control",
     * `ControlledByOpponent` scopes to the observer's opponents (Spiteful Banditry).
     */
    private fun fireCreaturesDiedBatchTrigger(
        state: GameState,
        ability: TriggeredAbility,
        sourceId: EntityId,
        sourceName: String,
        controllerId: EntityId,
        deathsByController: Map<EntityId, List<CreatureDeathInfo>>,
        triggers: MutableList<PendingTrigger>
    ) {
        val trigger = ability.trigger
        if (trigger !is EventPattern.CreaturesYouControlDiedEvent) return

        // The filter's controller predicate scopes which players' deaths count, relative to the
        // observer (the trigger's controller). Defaults to "you control".
        val controllerPredicate = trigger.filter.controllerPredicate
        fun controllerMatches(deathControllerId: EntityId): Boolean = when (controllerPredicate) {
            null, com.wingedsheep.sdk.scripting.predicates.ControllerPredicate.ControlledByYou ->
                deathControllerId == controllerId
            com.wingedsheep.sdk.scripting.predicates.ControllerPredicate.ControlledByOpponent ->
                deathControllerId in state.getOpponents(controllerId)
            // "whenever one or more creatures die" — any controller's creatures count (Chainsaw).
            com.wingedsheep.sdk.scripting.predicates.ControllerPredicate.ControlledByAny -> true
            else -> controllerPredicate.evaluateWith { leaf ->
                when (leaf) {
                    com.wingedsheep.sdk.scripting.predicates.ControllerPredicate.ControlledByYou ->
                        deathControllerId == controllerId
                    com.wingedsheep.sdk.scripting.predicates.ControllerPredicate.ControlledByOpponent ->
                        deathControllerId in state.getOpponents(controllerId)
                    else -> null
                }
            }
        }

        val scopedDeaths = deathsByController.entries
            .filter { controllerMatches(it.key) }
            .flatMap { it.value }

        // "one or more *other* creatures you control die" excludes the source's own death.
        val relevantDeaths = if (trigger.excludeSelf) {
            scopedDeaths.filter { it.entityId != sourceId }
        } else {
            scopedDeaths
        }
        if (relevantDeaths.isEmpty()) return

        // Which of the batch's deaths satisfy the trigger's filter. Evaluated against last-known
        // information (the permanents are already in the graveyard, and a token may already be
        // swept by 704.5d) through the same LKI-aware matcher as the per-object zone-change
        // trigger — so composites (`Creature or Artifact`), token/nontoken, subtypes and keywords
        // all read the snapshot. Controller scoping was already applied above, relative to the
        // observer, so the controller predicate is stripped before delegating.
        val cardFilter = trigger.filter.copy(controllerPredicate = null)
        val zonePattern = EventPattern.ZoneChangeEvent(
            filter = cardFilter, from = Zone.BATTLEFIELD, to = Zone.GRAVEYARD
        )
        fun deathMatchesFilter(info: CreatureDeathInfo): Boolean =
            matcher.matchesZoneChangeTrigger(
                zonePattern, TriggerBinding.ANY, info.event, sourceId, controllerId, state
            )

        val matchingDeaths = relevantDeaths.filter { deathMatchesFilter(it) }
        if (matchingDeaths.isEmpty()) return

        // "the total power of those creatures" — CR uses each creature's last-known power (buffs and
        // counters included); a graveyard card would report only printed power. Individual powers can
        // be negative, so the sum can be too (a token whose base P/T is that sum dies to state-based
        // actions if it is 0 or less).
        val batchTotalPower = matchingDeaths.sumOf { it.lastKnownPower ?: 0 }

        triggers.add(
            PendingTrigger(
                ability = ability,
                sourceId = sourceId,
                sourceName = sourceName,
                controllerId = controllerId,
                triggerContext = TriggerContext(diedBatchTotalPower = batchTotalPower),
                graveyardBatchCauseIds = matchingDeaths.map { it.entityId }
            )
        )
    }

    /**
     * Detect "whenever one or more [filtered] permanents you control enter the battlefield"
     * batching triggers.
     *
     * Groups ZoneChangeEvent with toZone == BATTLEFIELD by controller and fires the trigger
     * at most once per observer, regardless of how many permanents entered.
     */
    private fun detectPermanentsEnteredBatchTriggers(
        state: GameState,
        departed: DepartedEntryObservers,
        triggers: MutableList<PendingTrigger>,
        index: TriggerIndex
    ) {
        val events = departed.events
        // Collect all permanents that entered the battlefield this batch, with their controller.
        data class EnterInfo(
            val entityId: EntityId,
            val cardComponent: CardComponent,
            val isToken: Boolean,
            val controllerId: EntityId,
            val created: Boolean,
            val entryGroup: String?,
            val eventIndex: Int,
            val event: ZoneChangeEvent
        )
        val playedLands = events.filterIsInstance<com.wingedsheep.engine.core.LandPlayedEvent>()
            .mapTo(mutableSetOf()) { it.cardId }
        val enters = mutableListOf<EnterInfo>()
        for ((eventIndex, event) in events.withIndex()) {
            if (event is ZoneChangeEvent && event.toZone == Zone.BATTLEFIELD) {
                val entity = state.getEntity(event.entityId)
                val card = entity?.get<CardComponent>() ?: event.lastKnown?.copiableCard ?: continue
                val isToken = event.lastKnown?.wasToken ?: (entity?.has<TokenComponent>() == true)
                val controllerId = event.lastKnown?.controllerId
                    ?: entity?.get<ControllerComponent>()?.playerId ?: event.ownerId
                enters.add(EnterInfo(
                    event.entityId, card, isToken, controllerId, isToken && event.fromZone == null,
                    event.simultaneousEntryGroup, eventIndex, event
                ))
            }
        }
        if (enters.isEmpty()) return

        fun matchesCardPredicates(info: EnterInfo, filter: GameObjectFilter): Boolean =
            filter.cardPredicates.all { predicate ->
                when (predicate) {
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsCreature -> info.cardComponent.typeLine.isCreature
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsNoncreature -> !info.cardComponent.typeLine.isCreature
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsLand -> info.cardComponent.typeLine.isLand
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsNonland -> !info.cardComponent.typeLine.isLand
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsNonartifact -> !info.cardComponent.typeLine.isArtifact
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsPermanent -> info.cardComponent.typeLine.isPermanent
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasSubtype -> info.cardComponent.typeLine.hasSubtype(predicate.subtype)
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasAnyOfSubtypes ->
                        predicate.subtypes.any { info.cardComponent.typeLine.hasSubtype(it) }
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsArtifact -> info.cardComponent.typeLine.isArtifact
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsEnchantment -> info.cardComponent.typeLine.isEnchantment
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsToken -> info.isToken
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsNontoken -> !info.isToken
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsDoubleFaced ->
                        info.cardComponent.isDoubleFaced
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.BasePowerEquals,
                    is com.wingedsheep.sdk.scripting.predicates.CardPredicate.BaseToughnessEquals ->
                        predicateEvaluator.matchesCardPredicate(state, state.projectedState, info.entityId, predicate)
                    else -> true
                }
            }

        val live = index.getEntitiesForCategory(TriggerCategory.PERMANENTS_ENTERED_BATCH)
        val observers = entriesAsOfAny(state, enters.map { it.event }, live).map { it to null } +
            departed.visits.mapNotNull { visit ->
                val seen = enters.filter { visit.saw(it.eventIndex, it.event) }.map { it.event }
                if (seen.isEmpty()) null
                else visit.observer(state, index, seen, abilityResolver, cardRegistry)?.let { it to visit }
            }
        for ((entry, visit) in observers) {
            for (ability in entry.abilities) {
                val trigger = ability.trigger
                if (trigger !is EventPattern.PermanentsEnteredEvent) continue

                val observerId = entry.controllerId
                // The filter's controller predicate scopes which players' permanents count.
                // No predicate defaults to "you control" (the historical PermanentsEnteredEvent
                // semantics — "one or more permanents you control enter"); ControlledByOpponent
                // scopes to the observer's opponents (Kambal); ControlledByAny / others fall back
                // to the shared three-valued fold against the observer.
                val controllerPredicate = trigger.filter.controllerPredicate
                fun controllerMatches(enterControllerId: EntityId): Boolean = when (controllerPredicate) {
                    null, com.wingedsheep.sdk.scripting.predicates.ControllerPredicate.ControlledByYou ->
                        enterControllerId == observerId
                    com.wingedsheep.sdk.scripting.predicates.ControllerPredicate.ControlledByOpponent ->
                        enterControllerId in state.getOpponents(observerId)
                    else -> controllerPredicate.evaluateWith { leaf ->
                        when (leaf) {
                            com.wingedsheep.sdk.scripting.predicates.ControllerPredicate.ControlledByYou ->
                                enterControllerId == observerId
                            com.wingedsheep.sdk.scripting.predicates.ControllerPredicate.ControlledByOpponent ->
                                enterControllerId in state.getOpponents(observerId)
                            else -> null
                        }
                    }
                }

                // The permanents in this batch matching both the card filter and the controller
                // scope — these "caused" the trigger and are exposed to the payoff (CR 603.3b
                // groups them into a single batch trigger). "One or more OTHER …" wordings
                // (excludeSource) never count the trigger's own source entering.
                val matching = enters.filter { info ->
                    visit?.saw(info.eventIndex, info.event) != false &&
                        (!trigger.excludeSource || info.entityId != entry.entityId) &&
                        (!trigger.excludePlayedLands || info.entityId !in playedLands) &&
                        controllerMatches(info.controllerId) &&
                        ConditionalSelfGrants.hadAt(
                            info.event, entry.entityId, ability, entry.cardComponent.cardDefinitionId, cardRegistry
                        ) &&
                        if (trigger.createdOnly) {
                            info.created && matchesEntrant(
                                state, info.event, trigger.filter,
                                PredicateContext(controllerId = observerId, sourceId = entry.entityId)
                            )
                        } else if (info.event.lastKnown != null) {
                            matchesEntrant(
                                state, info.event, trigger.filter,
                                PredicateContext(controllerId = observerId, sourceId = entry.entityId)
                            )
                        } else matchesCardPredicates(info, trigger.filter)
                }

                if (matching.isEmpty()) continue
                // One resolution can contain several creation instructions (Wurmquake).
                val batches = if (trigger.createdOnly) matching.groupBy { it.entryGroup }.values else listOf(matching)
                for (batch in batches) {
                    val pending = PendingTrigger(
                        ability = ability,
                        sourceId = entry.entityId,
                        sourceName = entry.cardComponent.name,
                        controllerId = observerId,
                        triggerContext = TriggerContext(
                            capturedEntityIds = batch.map { it.entityId }
                        )
                    )
                    triggers.add(if (visit == null) pending else pending.fromDeparted(visit))
                }
            }
        }
    }

    /** Whether what [entry] put onto the battlefield matches [filter] there, now or, if it is gone, as it left. */
    private fun matchesEntrant(
        state: GameState, entry: ZoneChangeEvent, filter: GameObjectFilter, context: PredicateContext,
    ): Boolean = entry.lastKnown?.let { predicateEvaluator.matchesSnapshot(state, it, filter, context, Zone.BATTLEFIELD) }
        ?: predicateEvaluator.matches(state, state.projectedState, entry.entityId, filter, context)

    /**
     * Detect "When this Class becomes level N" triggers.
     *
     * When a ClassLevelChangedEvent is emitted, checks if the newly gained class level
     * has any ETB triggers (trigger = ZoneChangeEvent(to = BATTLEFIELD) with SELF binding)
     * and fires them.
     */
    private fun detectClassLevelUpTriggers(
        state: GameState,
        events: List<EngineGameEvent>,
        triggers: MutableList<PendingTrigger>
    ) {
        for (event in events) {
            if (event !is ClassLevelChangedEvent) continue

            val entity = state.getEntity(event.entityId) ?: continue
            val card = entity.get<CardComponent>() ?: continue
            val cardDef = cardRegistry.getCard(card.cardDefinitionId) ?: continue

            // Find the class level that was just gained
            val levelAbility = cardDef.classLevels.find { it.level == event.newLevel } ?: continue

            // Check for ETB triggers in the newly gained level
            for (ability in levelAbility.triggeredAbilities.withTextChangesOf(state, event.entityId)) {
                val trigger = ability.trigger
                // "When this Class becomes level N" is modeled as an ETB trigger
                if (trigger is EventPattern.ZoneChangeEvent &&
                    trigger.to == Zone.BATTLEFIELD &&
                    ability.binding == TriggerBinding.SELF
                ) {
                    triggers.add(
                        PendingTrigger(
                            ability = ability,
                            sourceId = event.entityId,
                            sourceName = card.name,
                            controllerId = event.controllerId,
                            triggerContext = TriggerContext()
                        )
                    )
                }
            }
        }
    }

    /**
     * Detect Saga chapter triggers from lore counter additions.
     *
     * When lore counters are added to a Saga, checks which chapter abilities should trigger.
     * The SagaComponent in the state has already been updated with the newly triggered chapters
     * (by TurnManager.addLoreCountersToSagas or StackResolver.enterPermanentOnBattlefield),
     * so we use the current lore count and the triggered chapters set to determine which
     * chapters to fire.
     */
    private fun detectSagaChapterTriggers(
        state: GameState,
        events: List<EngineGameEvent>,
        triggers: MutableList<PendingTrigger>
    ) {
        val registry = cardRegistry

        // Find all LORE counter addition events
        val loreEvents = events.filterIsInstance<CountersAddedEvent>().filter { it.counterType == CounterType.LORE }
        if (loreEvents.isEmpty()) return

        for (event in loreEvents) {
            val entityId = event.entityId
            val container = state.getEntity(entityId) ?: continue
            val cardComponent = container.get<CardComponent>() ?: continue
            val counters = container.get<CountersComponent>() ?: continue

            val sagaChapters = com.wingedsheep.engine.mechanics.SagaChapters.of(state, entityId, registry)
            if (sagaChapters.isEmpty()) continue

            val loreCount = counters.getCount(CounterType.LORE)
            // The previous lore count is current minus what was just added
            val previousLoreCount = loreCount - event.amount
            // Whoever controls the Saga now, which needn't be the player it entered under.
            val controllerId = state.controllerOf(entityId) ?: cardComponent.ownerId ?: continue
            val finalChapter = sagaChapters.last().chapter
            // Read ahead (CR 702.155a): the turn the Saga entered, a chapter can only trigger when
            // the Saga has exactly that chapter's number of lore counters — so the chapters
            // skipped by entering with N counters don't trigger.
            val readAheadEntryTurn = state.projectedState.hasKeyword(
                entityId, com.wingedsheep.sdk.core.Keyword.READ_AHEAD
            ) && container.has<com.wingedsheep.engine.state.components.battlefield.EnteredThisTurnComponent>()

            // Fire chapters that are newly reached by this counter addition
            for (chapter in sagaChapters) {
                if (readAheadEntryTurn && loreCount != chapter.chapter) continue
                // Chapter triggers if lore count now >= chapter number
                // AND it wasn't already triggered before this counter addition
                if (loreCount >= chapter.chapter && previousLoreCount < chapter.chapter) {
                    // Create a triggered ability for this chapter
                    val chapterAbility = TriggeredAbility.create(
                        id = AbilityId("saga_chapter_${chapter.chapter}"),
                        trigger = EventPattern.StepEvent(Step.PRECOMBAT_MAIN, Player.You),
                        binding = TriggerBinding.SELF,
                        effect = chapter.effect,
                        targetRequirement = chapter.targetRequirement,
                        additionalTargetRequirements = chapter.additionalTargetRequirements
                    ).let { ability -> TextChanges.of(state, entityId)?.let(ability::applyTextReplacement) ?: ability }

                    triggers.add(
                        PendingTrigger(
                            ability = chapterAbility,
                            sourceId = entityId,
                            sourceName = cardComponent.name,
                            controllerId = controllerId,
                            triggerContext = TriggerContext(),
                            // Mark this as a Saga chapter ability so a SagaChapterResolvedEvent is
                            // emitted when it resolves (Tom Bombadil's "final chapter resolves" cue).
                            sagaChapterInfo = SagaChapterInfo(
                                chapterNumber = chapter.chapter,
                                finalChapterNumber = finalChapter
                            )
                        )
                    )
                }
            }
        }
    }

    /**
     * Duplicate ETB and LTB triggers for [AdditionalETBOrLTBTriggers] static abilities
     * (Naban, Panharmonicon, Starfield Vocalist, Gandalf the White).
     *
     * For each ZoneChangeEvent whose `toZone == BATTLEFIELD` (entering) or whose `fromZone
     * == BATTLEFIELD` (leaving), checks every battlefield permanent whose static matches the
     * filter and the direction. For each match, duplicates triggers belonging to the
     * static's controller whose triggering entity is the cause and whose trigger pattern
     * matches the direction.
     *
     * Multiple copies are additive: N copies add N extra copies of each trigger.
     */
    private fun duplicateETBOrLTBTriggers(
        state: GameState,
        departed: DepartedEntryObservers,
        triggers: MutableList<PendingTrigger>
    ) {
        val registry = cardRegistry
        val projected = state.projectedState

        // Battlefield-boundary-crossing events: pure entering, or pure leaving. A same-batch
        // zone change that goes battlefield → battlefield is not a thing the engine emits, so
        // we don't have to disambiguate.
        val zoneEvents = departed.events.withIndex().mapNotNull { (i, event) ->
            (event as? ZoneChangeEvent)?.takeIf {
                it.toZone == Zone.BATTLEFIELD || (it.isBattlefieldDeparture && it.toZone != Zone.BATTLEFIELD)
            }?.let { i to it }
        }
        if (zoneEvents.isEmpty()) return

        data class Doubler(
            val controllerId: EntityId,
            val filter: GameObjectFilter,
            val sourceId: EntityId,
            val mustBeYouControl: Boolean,
            val directions: Set<BattlefieldDirection>,
            /** Set for one that has left since: it doubles what the entries it saw caused. */
            val visit: DepartedEntryObservers.Visit? = null,
        )
        val doublers = mutableListOf<Doubler>()

        for (permanentId in projected.staticAbilityHolders(state, registry)) {
            val container = state.getEntity(permanentId) ?: continue
            val card = container.get<CardComponent>() ?: continue
            if (container.hasHiddenText || projected.hasLostAllAbilities(permanentId)) continue
            val controllerId = projected.getController(permanentId) ?: continue
            val cardDef = registry.getCard(card.cardDefinitionId) ?: continue

            // Route through RoomFaceStatics so a doubler printed on an *unlocked* Room face
            // (CR 709.5) is honoured, not just one in the card's top-level script.
            for (ability in RoomFaceStatics.activeStaticAbilities(state, permanentId, container, cardDef)) {
                if (ability is AdditionalETBOrLTBTriggers) {
                    doublers.add(
                        Doubler(
                            controllerId = controllerId,
                            filter = ability.filter,
                            sourceId = permanentId,
                            mustBeYouControl = ability.mustBeYouControl,
                            directions = ability.directions,
                        )
                    )
                }
            }
        }

        for (visit in departed.visits) {
            for (ability in visit.staticAbilities(state, registry)) {
                if (ability is AdditionalETBOrLTBTriggers) doublers.add(
                    Doubler(visit.controllerId, ability.filter, visit.entityId, ability.mustBeYouControl, ability.directions, visit)
                )
            }
        }

        if (doublers.isEmpty()) return

        val duplicates = mutableListOf<PendingTrigger>()

        for ((eventIndex, event) in zoneEvents) {
            val direction = if (event.toZone == Zone.BATTLEFIELD) BattlefieldDirection.ENTERING
                else BattlefieldDirection.LEAVING
            val causeEntityId = event.entityId

            for (doubler in doublers) {
                if (direction !in doubler.directions) continue
                if (doubler.visit != null &&
                    (direction == BattlefieldDirection.LEAVING || !doubler.visit.saw(eventIndex, event))) continue

                if (doubler.mustBeYouControl) {
                    // Entering → consult projected controller, unless it has left again since.
                    // Leaving → projected state has no entry; use the last-known controller
                    // snapshotted on the ZoneChangeEvent, falling back to owner.
                    val causeController = when (direction) {
                        BattlefieldDirection.ENTERING ->
                            event.lastKnown?.controllerId ?: projected.getController(causeEntityId) ?: event.ownerId
                        BattlefieldDirection.LEAVING ->
                            event.lastKnown?.controllerId ?: event.ownerId
                    }
                    if (causeController != doubler.controllerId) continue
                }

                if (doubler.filter != GameObjectFilter.Any) {
                    if (!causeMatchesDoublerFilter(
                            state, projected, event, direction,
                            doubler.filter, doubler.controllerId, doubler.sourceId
                        )) continue
                }

                for (trigger in triggers) {
                    if (trigger.triggerContext.triggeringEntityId != causeEntityId) continue
                    if (trigger.controllerId != doubler.controllerId) continue

                    val triggerEvent = trigger.ability.trigger
                    if (triggerEvent !is EventPattern.ZoneChangeEvent) continue
                    when (direction) {
                        BattlefieldDirection.ENTERING ->
                            if (triggerEvent.to != Zone.BATTLEFIELD) continue
                        BattlefieldDirection.LEAVING ->
                            if (triggerEvent.from != Zone.BATTLEFIELD) continue
                    }

                    duplicates.add(trigger)
                }
            }
        }

        triggers.addAll(duplicates)
    }

    /**
     * Does the entity that crossed the battlefield boundary in [event] match the doubler's [filter]?
     *
     * Entering: the cause is live on the battlefield, so projected state is authoritative — match
     * directly ([matchesEntrant], which also answers for one that has left again since).
     *
     * Leaving: the cause is no longer on the battlefield. Its base entity (now in the graveyard)
     * carries only its printed type line — the projected types it had on the battlefield are gone —
     * and a token cause may even have been swept by 704.5d. Per CR 603.10a leaves-the-battlefield
     * checks look back in time, so we evaluate the filter against the entity's last-known type line
     * (snapshotted on the [ZoneChangeEvent]), mirroring `TriggerMatcher.matchesZoneChangeTrigger`.
     * We overlay that type line onto the cause entity (synthesizing a minimal one if it was swept)
     * and reuse the full filter engine, so `or`/color/subtype predicates all resolve correctly.
     * Without this, a creature that was an artifact/legendary only via a continuous effect (e.g.
     * a creature turned into an artifact, then destroyed) would silently fail Gandalf the White's
     * `Artifact ∨ Legendary` filter and the trigger it caused wouldn't be doubled.
     */
    private fun causeMatchesDoublerFilter(
        state: GameState,
        projected: ProjectedState,
        event: ZoneChangeEvent,
        direction: BattlefieldDirection,
        filter: GameObjectFilter,
        controllerId: EntityId,
        sourceId: EntityId
    ): Boolean {
        val context = PredicateContext(controllerId = controllerId, sourceId = sourceId)

        if (direction == BattlefieldDirection.ENTERING) {
            return matchesEntrant(state, event, filter, context)
        }

        val lastKnownTypeLine = event.lastKnown?.typeLine
        val existing = state.getEntity(event.entityId)
        val existingCard = existing?.get<CardComponent>()
        val overlayCard = when {
            existingCard != null ->
                existingCard.copy(typeLine = lastKnownTypeLine ?: existingCard.typeLine)
            lastKnownTypeLine != null -> CardComponent(
                cardDefinitionId = event.lastKnown.cardDefinitionId ?: event.entityName,
                name = event.entityName,
                manaCost = ManaCost.ZERO,
                typeLine = lastKnownTypeLine
            )
            else -> return false
        }
        // Off-battlefield, so the original `projected` has no entry for this id and matches() falls
        // back to the overlaid card's type line. No projection recompute needed.
        val overlayState = state.withEntity(
            event.entityId,
            (existing ?: ComponentContainer.EMPTY).withComponent(overlayCard)
        )
        return predicateEvaluator.matches(overlayState, projected, event.entityId, filter, context)
    }

    /**
     * Duplicate triggers caused by a creature being declared as an attacker for
     * [AdditionalAttackTriggers] static abilities (Windcrag Siege's Mardu mode).
     *
     * The attack-cause analogue of [duplicateETBTriggers]: for each [AttackersDeclaredEvent], if a
     * permanent the doubler controls has an attack-related triggered ability ("whenever a creature
     * attacks" / "whenever you attack") that fired from that event, that trigger fires an additional
     * time per copy. Only the declared attackers matching [AdditionalAttackTriggers.attackerFilter]
     * count as the cause; if the trigger names a specific attacker (per-attacker AttackEvent), that
     * attacker must match.
     *
     * Multiple copies are additive: N copies add N extra firings of each affected trigger.
     */
    private fun duplicateAttackTriggers(
        state: GameState,
        events: List<EngineGameEvent>,
        triggers: MutableList<PendingTrigger>
    ) {
        val attackEvents = events.filterIsInstance<AttackersDeclaredEvent>()
        if (attackEvents.isEmpty() || triggers.isEmpty()) return

        val registry = cardRegistry
        val projected = state.projectedState

        data class AttackDoubler(
            val controllerId: EntityId,
            val filter: GameObjectFilter,
            val sourceId: EntityId,
        )
        val doublers = mutableListOf<AttackDoubler>()

        for (permanentId in state.getBattlefield()) {
            val container = state.getEntity(permanentId) ?: continue
            val card = container.get<CardComponent>() ?: continue
            if (container.hasHiddenText || projected.hasLostAllAbilities(permanentId)) continue
            val controllerId = projected.getController(permanentId) ?: continue
            val cardDef = registry.getCard(card.cardDefinitionId) ?: continue
            val classLevel = container.get<ClassLevelComponent>()?.currentLevel
            for (ability in cardDef.script.effectiveStaticAbilities(classLevel).withTextChangesOf(state, permanentId)) {
                // Unwrap mode/condition-gated abilities (e.g. Windcrag Siege's Mardu mode) and
                // honor the gate against this source permanent.
                val unwrapped: AdditionalAttackTriggers? = when (ability) {
                    is AdditionalAttackTriggers -> ability
                    is ConditionalStaticAbility ->
                        (ability.ability as? AdditionalAttackTriggers)?.takeIf {
                            conditionEvaluator.evaluate(
                                state, ability.condition,
                                EffectContext(sourceId = permanentId, controllerId = controllerId)
                            )
                        }
                    else -> null
                }
                if (unwrapped != null) {
                    doublers.add(AttackDoubler(controllerId, unwrapped.attackerFilter, permanentId))
                }
            }
        }

        if (doublers.isEmpty()) return

        val duplicates = mutableListOf<PendingTrigger>()
        // "A triggered ability of a permanent you control": an emblem's (or a graveyard card's)
        // attack trigger isn't a permanent's, so the doubler leaves it alone (Garruk, Apex
        // Predator's emblem under Isshin).
        val battlefield = state.getBattlefield().toSet()

        for (attackEvent in attackEvents) {
            for (doubler in doublers) {
                // Which declared attackers satisfy this doubler's filter (the "cause").
                val matchingAttackers = attackEvent.attackers.filter { attackerId ->
                    doubler.filter == GameObjectFilter.Any ||
                        predicateEvaluator.matches(
                            state, projected, attackerId, doubler.filter,
                            PredicateContext(controllerId = doubler.controllerId, sourceId = doubler.sourceId)
                        )
                }
                if (matchingAttackers.isEmpty()) continue

                for (trigger in triggers) {
                    if (trigger.controllerId != doubler.controllerId) continue
                    if (trigger.sourceId !in battlefield) continue

                    // Only attack-caused triggers: "whenever a creature attacks" / "whenever you attack".
                    val triggerEvent = trigger.ability.trigger
                    val isAttackTrigger = triggerEvent is EventPattern.AttackEvent ||
                        triggerEvent is EventPattern.YouAttackEvent
                    if (!isAttackTrigger) continue

                    // If the trigger names a specific attacker (per-attacker AttackEvent), that
                    // attacker must be one of the cause attackers. Triggers without a specific
                    // attacker (e.g. "whenever you attack") are caused by the attack as a whole.
                    val triggeringAttacker = trigger.triggerContext.triggeringEntityId
                    if (triggeringAttacker != null && triggeringAttacker !in matchingAttackers) continue

                    duplicates.add(trigger)
                }
            }
        }

        triggers.addAll(duplicates)
    }

    /**
     * Duplicate triggers caused by casting or copying a spell for [AdditionalCastOrCopyTriggers]
     * static abilities (Veyran, Voice of Duality). The cast-cause analogue of
     * [duplicateAttackTriggers]: a spell-cast / spell-copied triggered ability of a permanent the
     * doubler's controller controls, whose triggering spell that player cast or copied and that matches
     * the doubler's spell filter, fires an additional time per copy.
     */
    private fun duplicateCastOrCopyTriggers(
        state: GameState,
        events: List<EngineGameEvent>,
        triggers: MutableList<PendingTrigger>
    ) {
        if (triggers.isEmpty()) return
        // (spell, the player who cast or copied it)
        val spells = events.mapNotNull { event ->
            when (event) {
                is SpellCastEvent -> event.spellEntityId to event.casterId
                is com.wingedsheep.engine.core.SpellCopiedEvent -> event.copyEntityId to event.controllerId
                else -> null
            }
        }
        if (spells.isEmpty()) return

        val projected = state.projectedState
        data class CastDoubler(val controllerId: EntityId, val filter: GameObjectFilter, val sourceId: EntityId)
        val doublers = mutableListOf<CastDoubler>()
        for (permanentId in state.getBattlefield()) {
            val container = state.getEntity(permanentId) ?: continue
            val card = container.get<CardComponent>() ?: continue
            if (container.hasHiddenText || projected.hasLostAllAbilities(permanentId)) continue
            val controllerId = projected.getController(permanentId) ?: continue
            val cardDef = cardRegistry.getCard(card.cardDefinitionId) ?: continue
            val classLevel = container.get<ClassLevelComponent>()?.currentLevel
            for (ability in cardDef.script.effectiveStaticAbilities(classLevel).withTextChangesOf(state, permanentId)) {
                val unwrapped: AdditionalCastOrCopyTriggers? = when (ability) {
                    is AdditionalCastOrCopyTriggers -> ability
                    is ConditionalStaticAbility ->
                        (ability.ability as? AdditionalCastOrCopyTriggers)?.takeIf {
                            conditionEvaluator.evaluate(
                                state, ability.condition,
                                EffectContext(sourceId = permanentId, controllerId = controllerId)
                            )
                        }
                    else -> null
                }
                if (unwrapped != null) doublers.add(CastDoubler(controllerId, unwrapped.spellFilter, permanentId))
            }
        }
        if (doublers.isEmpty()) return

        val battlefield = state.getBattlefield().toSet()
        val duplicates = mutableListOf<PendingTrigger>()
        for (doubler in doublers) {
            val causes = spells.filter { (spellId, playerId) ->
                playerId == doubler.controllerId && predicateEvaluator.matches(
                    state, projected, spellId, doubler.filter,
                    PredicateContext(controllerId = doubler.controllerId, sourceId = doubler.sourceId)
                )
            }.map { it.first }.toSet()
            if (causes.isEmpty()) continue
            for (trigger in triggers) {
                if (trigger.controllerId != doubler.controllerId) continue
                // "of a permanent you control" — not a spell's own cast trigger, not an emblem.
                if (trigger.sourceId !in battlefield) continue
                if (!isSpellCastOrCopiedPattern(trigger.ability.trigger)) continue
                if (trigger.triggerContext.triggeringEntityId !in causes) continue
                duplicates.add(trigger)
            }
        }
        triggers.addAll(duplicates)
    }

    /**
     * Duplicate triggers caused by damage for [AdditionalDamageTriggers] statics (Felix Five-Boots;
     * Wayta, Trainer Prodigy). A damage-triggered ability of a permanent the doubler's controller
     * controls fires an additional time per copy when a hit that raised it matches the doubler's
     * source, recipient and damage type. Several matching hits behind one trigger still add one copy.
     */
    private fun duplicateDamageTriggers(
        state: GameState,
        events: List<EngineGameEvent>,
        triggers: MutableList<PendingTrigger>
    ) {
        if (triggers.isEmpty()) return
        val hits = events.filterIsInstance<DamageDealtEvent>()
        if (hits.isEmpty()) return
        val projected = state.projectedState
        val battlefield = state.getBattlefield().toSet()
        val duplicates = mutableListOf<PendingTrigger>()
        for (id in battlefield) {
            val controller = projected.getController(id) ?: continue
            val permanent = state.getEntity(id) ?: continue
            if (permanent.hasHiddenText || projected.hasLostAllAbilities(id)) continue
            val card = permanent.get<CardComponent>() ?: continue
            val definition = cardRegistry.getCard(card.cardDefinitionId) ?: continue
            for (ability in definition.script.effectiveStaticAbilities(permanent.get<ClassLevelComponent>()?.currentLevel).withTextChangesOf(state, id)) {
                val doubler = when (ability) {
                    is AdditionalDamageTriggers -> ability
                    is ConditionalStaticAbility -> (ability.ability as? AdditionalDamageTriggers)?.takeIf {
                        conditionEvaluator.evaluate(
                            state, ability.condition, EffectContext(sourceId = id, controllerId = controller)
                        )
                    }
                    else -> null
                } ?: continue
                val causes = hits.filter { hit ->
                    matcher.matchesDamageType(doubler.damageType, hit) &&
                        (doubler.sourceFilter == null || hit.sourceId != null) &&
                        matcher.matchesDamageSourceFilter(doubler.sourceFilter, hit, state, controller, id) &&
                        predicateEvaluator.matchesRecipient(
                            state, projected, hit.targetId, doubler.recipient,
                            PredicateContext(controllerId = controller, sourceId = id),
                            lastKnown = hit.targetLastKnown,
                        )
                }
                if (causes.isEmpty()) continue
                triggers.filterTo(duplicates) { trigger ->
                    trigger.controllerId == controller && trigger.sourceId in battlefield &&
                        causes.any { raisedByDamage(state, trigger, it) }
                }
            }
        }
        triggers.addAll(duplicates)
    }

    /**
     * Whether [hit] is (part of) the damage event that raised [trigger]; false for anything but a
     * damage trigger. A trigger that stands for several simultaneous hits is matched against each of
     * them, not just the one its context names: see [foldSimultaneousEvents] and the batch detectors.
     */
    private fun raisedByDamage(state: GameState, trigger: PendingTrigger, hit: DamageDealtEvent): Boolean {
        val context = trigger.triggerContext
        val sources = context.capturedEntityIds.orEmpty().ifEmpty { listOfNotNull(context.triggeringEntityId) }
        return when (val event = trigger.ability.trigger) {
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
                    (trigger.ability.binding != TriggerBinding.SELF || hit.sourceId == trigger.sourceId)
                context.damageSourceId != hit.sourceId -> false
                else -> event.recipient == Recipient.Any || hit.targetId == context.damageRecipientId
            }
            is EventPattern.DamageReceivedEvent -> hit.targetId == context.damageRecipientId &&
                (event.source == null || hit.sourceId == context.damageSourceId)
            else -> context.damageRecipientId == hit.targetId && context.damageSourceId == hit.sourceId
        }
    }

    /**
     * Duplicate triggers caused by a player gaining life for [AdditionalLifeGainTriggers] statics
     * (Dr. Beverly Crusher). A life-gain triggered ability of a permanent the doubler's controller
     * controls, triggered by that same player gaining life, fires an additional time per copy.
     */
    private fun duplicateLifeGainTriggers(
        state: GameState,
        events: List<EngineGameEvent>,
        triggers: MutableList<PendingTrigger>
    ) {
        if (triggers.isEmpty()) return
        val gainers = events.mapNotNullTo(mutableSetOf()) { event ->
            (event as? LifeChangedEvent)?.takeIf { it.reason == LifeChangeReason.LIFE_GAIN }?.playerId
        }
        if (gainers.isEmpty()) return

        val projected = state.projectedState
        val doublersByPlayer = mutableMapOf<EntityId, Int>()
        for (permanentId in state.getBattlefield()) {
            val container = state.getEntity(permanentId) ?: continue
            val card = container.get<CardComponent>() ?: continue
            if (container.hasHiddenText || projected.hasLostAllAbilities(permanentId)) continue
            val controllerId = projected.getController(permanentId) ?: continue
            if (controllerId !in gainers) continue
            val cardDef = cardRegistry.getCard(card.cardDefinitionId) ?: continue
            val classLevel = container.get<ClassLevelComponent>()?.currentLevel
            for (ability in cardDef.script.effectiveStaticAbilities(classLevel).withTextChangesOf(state, permanentId)) {
                val applies = when (ability) {
                    is AdditionalLifeGainTriggers -> true
                    is ConditionalStaticAbility -> ability.ability is AdditionalLifeGainTriggers &&
                        conditionEvaluator.evaluate(
                            state, ability.condition,
                            EffectContext(sourceId = permanentId, controllerId = controllerId)
                        )
                    else -> false
                }
                if (applies) doublersByPlayer.merge(controllerId, 1, Int::plus)
            }
        }
        if (doublersByPlayer.isEmpty()) return

        val battlefield = state.getBattlefield().toSet()
        val duplicates = mutableListOf<PendingTrigger>()
        for (trigger in triggers) {
            val copies = doublersByPlayer[trigger.controllerId] ?: continue
            // "of a permanent you control" — not an emblem's or a spell's ability.
            if (trigger.sourceId !in battlefield) continue
            if (!isLifeGainPattern(trigger.ability.trigger)) continue
            // "you gaining life" — the life gain that caused it is the doubler controller's own.
            if (trigger.triggerContext.triggeringPlayerId != trigger.controllerId) continue
            repeat(copies) { duplicates.add(trigger) }
        }
        triggers.addAll(duplicates)
    }

    private fun isLifeGainPattern(pattern: EventPattern): Boolean = when (pattern) {
        is EventPattern.LifeGainEvent -> true
        is EventPattern.AnyOf -> pattern.events.any(::isLifeGainPattern)
        else -> false
    }

    /**
     * Duplicate room abilities (CR 309.4c) for [AdditionalDungeonRoomTriggers]: each copy controlled
     * by a dungeon card's owner adds one more firing of every room ability that dungeon card is the
     * source of. Copies are additive.
     */
    private fun duplicateDungeonRoomTriggers(
        state: GameState,
        triggers: MutableList<PendingTrigger>
    ) {
        val rooms = triggers.filter(DungeonRoomAbilities::isRoomAbility)
        if (rooms.isEmpty()) return

        val projected = state.projectedState
        val doublersByPlayer = mutableMapOf<EntityId, Int>()
        for (permanentId in state.getBattlefield()) {
            val container = state.getEntity(permanentId) ?: continue
            val card = container.get<CardComponent>() ?: continue
            if (container.hasHiddenText || projected.hasLostAllAbilities(permanentId)) continue
            val controllerId = projected.getController(permanentId) ?: continue
            val cardDef = cardRegistry.getCard(card.cardDefinitionId) ?: continue
            val classLevel = container.get<ClassLevelComponent>()?.currentLevel
            for (ability in cardDef.script.effectiveStaticAbilities(classLevel).withTextChangesOf(state, permanentId)) {
                val applies = when (ability) {
                    is AdditionalDungeonRoomTriggers -> true
                    is ConditionalStaticAbility -> ability.ability is AdditionalDungeonRoomTriggers &&
                        conditionEvaluator.evaluate(
                            state, ability.condition,
                            EffectContext(sourceId = permanentId, controllerId = controllerId)
                        )
                    else -> false
                }
                if (applies) doublersByPlayer.merge(controllerId, 1, Int::plus)
            }
        }
        if (doublersByPlayer.isEmpty()) return

        // A dungeon's owner controls its room abilities (CR 309.4c), so the controller is the owner.
        for (room in rooms) repeat(doublersByPlayer[room.controllerId] ?: 0) { triggers.add(room) }
    }

    private fun isSpellCastOrCopiedPattern(pattern: EventPattern): Boolean = when (pattern) {
        is EventPattern.SpellCastEvent,
        is EventPattern.SpellCopiedEvent,
        is EventPattern.NthSpellCastEvent -> true
        is EventPattern.AnyOf -> pattern.events.any(::isSpellCastOrCopiedPattern)
        else -> false
    }

    /**
     * Duplicate death/leave-the-battlefield triggers for [AdditionalDeathTriggers] static abilities
     * (Teysa Karlov; The Masamune's granted ability). The death-cause analogue of
     * [duplicateAttackTriggers]: for each creature put into a graveyard from the battlefield this
     * batch, a scoped source's triggered ability that fired *from that death* triggers an additional
     * time per doubler.
     *
     * Only *death/leave-the-battlefield* triggers are doubled ("dies", "leaves the battlefield" by
     * dying) - abilities responding to the event that *caused* the death (e.g. "whenever you
     * sacrifice a creature") are not doubled, per the printed rulings. That falls out naturally:
     * their EventPattern is not a battlefield-exit [EventPattern.ZoneChangeEvent], so
     * [isDeathCausedTrigger] rejects them.
     *
     * Multiple copies are additive: N doublers add N extra firings of each affected trigger (N+1
     * total), matching the rulings (two Masamunes on emblems -> three firings, not four).
     *
     * Leaves-the-battlefield abilities look back in time (CR 603.10a), on both sides:
     *  - a trigger whose *source* left the battlefield in this batch (a creature's own "when this
     *    creature dies", another permanent leaving alongside the dying creature) is scoped by that
     *    source's last-known information - its controller and characteristics as it last existed
     *    on the battlefield, and the attachments it carried (The Masamune on the creature it
     *    equipped);
     *  - a *doubler* that left the battlefield in this batch (Drivnod dying alongside the creature,
     *    or dying itself) still doubles, recovered from its last-known card definition.
     */
    private fun duplicateDeathTriggers(
        state: GameState,
        events: List<EngineGameEvent>,
        triggers: MutableList<PendingTrigger>
    ) {
        if (triggers.isEmpty()) return

        // Creatures put into a graveyard from the battlefield this batch, taking continuous effects
        // into account via last-known type line (an animated land that dies counts, CR 700.4).
        val dyingCreatures = events.filterIsInstance<ZoneChangeEvent>()
            .filter { it.isBattlefieldDeparture && it.toZone == Zone.GRAVEYARD }
            .filter { it.lastKnown?.typeLine?.isCreature == true }
            .map { it.entityId }
            .toSet()
        if (dyingCreatures.isEmpty()) return

        val registry = cardRegistry
        val projected = state.projectedState
        val battlefield = state.getBattlefield().toSet()

        // Last-known information of every permanent that left the battlefield this batch (CR
        // 603.10a): read for departed trigger sources and departed doublers alike.
        val departed = events.filterIsInstance<ZoneChangeEvent>()
            .filter { it.isBattlefieldDeparture && it.lastKnown != null && it.entityId !in battlefield }
            .associateBy { it.entityId }

        data class DeathDoubler(
            val sourceId: EntityId,
            val controllerId: EntityId,
            val ability: AdditionalDeathTriggers,
            /** The creature the doubler is attached to — live, or last-known for a departed doubler. */
            val attachedTo: EntityId?,
        )
        val doublers = mutableListOf<DeathDoubler>()
        fun collect(
            sourceId: EntityId, controllerId: EntityId, cardDefinitionId: String, classLevel: Int?, attachedTo: EntityId?,
            text: TextReplacer?,
        ) {
            val cardDef = registry.getCard(cardDefinitionId) ?: return
            for (ability in cardDef.script.effectiveStaticAbilities(classLevel).applyTextReplacement(text)) {
                val unwrapped: AdditionalDeathTriggers? = when (ability) {
                    is AdditionalDeathTriggers -> ability
                    is ConditionalStaticAbility ->
                        (ability.ability as? AdditionalDeathTriggers)?.takeIf {
                            conditionEvaluator.evaluate(
                                state, ability.condition,
                                EffectContext(sourceId = sourceId, controllerId = controllerId)
                            )
                        }
                    else -> null
                }
                if (unwrapped != null) doublers.add(DeathDoubler(sourceId, controllerId, unwrapped, attachedTo))
            }
        }
        for (permanentId in battlefield) {
            val container = state.getEntity(permanentId) ?: continue
            val card = container.get<CardComponent>() ?: continue
            if (container.hasHiddenText || projected.hasLostAllAbilities(permanentId)) continue
            val controllerId = projected.getController(permanentId) ?: continue
            collect(
                permanentId, controllerId, card.cardDefinitionId,
                container.get<ClassLevelComponent>()?.currentLevel,
                container.get<AttachedToComponent>()?.targetId, TextChanges.of(state, permanentId)
            )
        }
        // A doubler that left the battlefield alongside the dying creature still applies (Drivnod
        // ruling: "a creature dying at the same time as Drivnod (including Drivnod itself dying)").
        for (event in departed.values) {
            val snapshot = event.lastKnown ?: continue
            if (snapshot.lostAllAbilities || snapshot.hadHiddenText) continue
            val cardDefId = snapshot.cardDefinitionId ?: continue
            collect(event.entityId, snapshot.controllerId ?: event.ownerId, cardDefId, null, snapshot.attachedTo, snapshot.textChanges)
        }
        if (doublers.isEmpty()) return

        val duplicates = mutableListOf<PendingTrigger>()
        val originals = triggers.toList()
        for (doubler in doublers) {
            val attachedCreatureId = if (doubler.ability.attachedCreature) doubler.attachedTo else null
            val controlledFilter = doubler.ability.permanentsYouControl
            val context = PredicateContext(controllerId = doubler.controllerId, sourceId = doubler.sourceId)
            for (trigger in originals) {
                if (trigger.controllerId != doubler.controllerId) continue
                if (!isDeathCausedTrigger(trigger, dyingCreatures)) continue
                val src = trigger.sourceId
                val departedSource = departed[src]?.lastKnown
                val inScope = when {
                    attachedCreatureId != null && src == attachedCreatureId -> true
                    // The equipped creature died carrying this Equipment (its own dies trigger).
                    doubler.ability.attachedCreature && departedSource != null &&
                        doubler.sourceId in departedSource.attachmentIds -> true
                    controlledFilter != null && src in battlefield &&
                        predicateEvaluator.matches(state, projected, src, controlledFilter, context) -> true
                    // A source that left the battlefield this batch was "a permanent you control"
                    // as it last existed there (CR 603.10a).
                    controlledFilter != null && departedSource != null &&
                        departedSource.controllerId == doubler.controllerId &&
                        predicateEvaluator.matchesSnapshot(state, departedSource, controlledFilter, context) -> true
                    doubler.ability.includeEmblems && isEmblemOwnedBy(state, src, doubler.controllerId) -> true
                    else -> false
                }
                if (inScope) duplicates.add(trigger)
            }
        }
        triggers.addAll(duplicates)
    }

    /**
     * A pending trigger is "death-caused" when its [EventPattern] responds to a permanent being put
     * into a graveyard from the battlefield (dies / leaves-the-battlefield-by-dying) and the specific
     * triggering entity is one of the creatures that died this batch. Batch "creatures you control
     * died" triggers are inherently death-caused. Sacrifice/destroy triggers use non-battlefield-exit
     * patterns and so never match here.
     */
    private fun isDeathCausedTrigger(trigger: PendingTrigger, dyingCreatures: Set<EntityId>): Boolean {
        return when (val pattern = trigger.ability.trigger) {
            is EventPattern.ZoneChangeEvent -> {
                if (pattern.from != Zone.BATTLEFIELD) return false
                if (pattern.to != null && pattern.to != Zone.GRAVEYARD) return false
                trigger.triggerContext.triggeringEntityId in dyingCreatures
            }
            is EventPattern.CreatureDealtDamageBySourceDiesEvent ->
                trigger.triggerContext.triggeringEntityId in dyingCreatures
            is EventPattern.CreaturesYouControlDiedEvent -> true
            else -> false
        }
    }

    /** True if [entityId] is an emblem (synthetic [EmblemSourceComponent] source) owned by [controllerId]. */
    private fun isEmblemOwnedBy(state: GameState, entityId: EntityId, controllerId: EntityId): Boolean {
        val container = state.getEntity(entityId) ?: return false
        if (container.get<EmblemSourceComponent>() == null) return false
        return container.get<ControllerComponent>()?.playerId == controllerId
    }

    /**
     * Duplicate triggers for [AdditionalSourceTriggers] static abilities (e.g., Twinflame Travelers),
     * printed or granted by a resolving effect (Lwaxana Troi) — see [SourceTriggerDoublers].
     *
     * For each pending trigger whose source permanent matches a doubler's filter and is
     * controlled by the doubler's controller, add an extra copy. Self-exclusion (the doubler's
     * own source) is honoured per [AdditionalSourceTriggers.excludeSelf].
     *
     * Multiple copies are additive: N doublers each cause one extra firing per matching trigger,
     * yielding N+1 total firings.
     *
     * How often an ability triggers on an entry is settled as the entry happens (CR 603.2d): a doubler
     * that saw it counts though it has left since, and a source that has is judged as it was
     * ([DepartedEntryObservers]).
     */
    private fun duplicateSourceTriggers(
        state: GameState,
        triggers: MutableList<PendingTrigger>,
        departed: DepartedEntryObservers? = null,
    ) {
        if (triggers.isEmpty()) return
        val doublers = sourceTriggerDoublers.collect(state).map { it to null } +
            departed?.visits.orEmpty().flatMap { visit ->
                visit.staticAbilities(state, cardRegistry).filterIsInstance<AdditionalSourceTriggers>()
                    .mapNotNull { sourceTriggerDoublers.departed(state, visit, it) }.map { it to visit }
            }
        if (doublers.isEmpty()) return

        val battlefield = state.getBattlefield().toSet()
        val sourceVisits = departed?.visits.orEmpty().associateBy { it.entityId }
        fun DepartedEntryObservers.Visit.sawCauseOf(trigger: PendingTrigger): Boolean {
            val entrants = trigger.triggerContext.capturedEntityIds.orEmpty() + listOfNotNull(trigger.triggerContext.triggeringEntityId)
            return departed?.events.orEmpty().withIndex().any { (i, event) ->
                event is ZoneChangeEvent && event.toZone == Zone.BATTLEFIELD && event.entityId in entrants && saw(i, event)
            }
        }

        val duplicates = mutableListOf<PendingTrigger>()
        // Iterate over a snapshot so duplicates added by earlier doublers don't re-multiply.
        val originals = triggers.toList()
        for ((doubler, visit) in doublers) {
            for (trigger in originals) {
                val entryCaused = trigger.isEntryCaused()
                if (visit != null && !(entryCaused && visit.sawCauseOf(trigger))) continue
                if (sourceTriggerDoublers.doubles(
                        state, doubler, trigger.sourceId, trigger.controllerId, triggerCauseOf(trigger),
                        departedSource = if (entryCaused && trigger.sourceId !in battlefield) sourceVisits[trigger.sourceId]?.departure?.lastKnown else null,
                    )
                ) {
                    duplicates.add(trigger)
                }
            }
        }

        triggers.addAll(duplicates)
    }

    /**
     * Detect "When you unlock this door" triggers (CR 709.5h, DSK Rooms).
     *
     * Face-aware: for each [DoorUnlockedEvent], we look up the Room's `cardFaces[i]` whose
     * id matches the unlocked face id and add SELF-bound `OnDoorUnlocked` triggers from
     * *that* face's script only. This ensures that already-unlocked faces' "when you
     * unlock this door" abilities don't re-fire when a *different* door is unlocked.
     *
     * Both ETB-time unlocks (from the cast face) and unlock-action transitions emit
     * [DoorUnlockedEvent], so both paths feed through here.
     */
    private fun detectDoorUnlockedTriggers(
        state: GameState,
        events: List<EngineGameEvent>,
        triggers: MutableList<PendingTrigger>
    ) {
        for (event in events) {
            if (event !is DoorUnlockedEvent) continue
            val container = state.getEntity(event.roomId) ?: continue
            val cardComponent = container.get<CardComponent>() ?: continue
            val roomComp = container.get<RoomComponent>() ?: continue
            val cardDef = cardRegistry.getCard(cardComponent.cardDefinitionId) ?: continue
            val face = cardDef.cardFaces.firstOrNull {
                RoomFaceId(it.name) == event.faceId
            } ?: continue

            // Sanity-check: only fire if the face is currently unlocked (the engine emits
            // the event right after applying the unlock, so this should always be true).
            if (event.faceId !in roomComp.unlocked) continue

            for (ability in face.script.effectiveTriggeredAbilities(null).withTextChangesOf(state, event.roomId)) {
                if (ability.trigger !is EventPattern.DoorUnlockedEvent) continue
                if (ability.binding != TriggerBinding.SELF) continue
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = event.roomId,
                        sourceName = cardComponent.name,
                        controllerId = event.controllerId,
                        triggerContext = TriggerContext(triggeringEntityId = event.roomId)
                    )
                )
            }
        }
    }

    /**
     * Detect "when you gain control of this from another player" (Risky Move) and "when you lose
     * control of this" triggers on the permanent whose control just changed.
     */
    private fun detectControlChangeTriggers(
        state: GameState,
        statics: BattlefieldStaticsIndex,
        event: ControlChangedEvent,
        triggers: MutableList<PendingTrigger>
    ) {
        val entityId = event.permanentId
        val container = state.getEntity(entityId) ?: return
        val cardComponent = container.get<CardComponent>() ?: return

        // Only fire if control actually changed
        if (event.oldControllerId == event.newControllerId) return

        val abilities = abilityResolver.getTriggeredAbilities(entityId, cardComponent.cardDefinitionId, state, statics)

        for (ability in abilities) {
            if (ability.binding != TriggerBinding.SELF) continue
            for (pattern in controlChangeAtoms(ability.trigger)) {
                // "When you lose control of this" looks back in time (CR 603.10): the player who
                // controlled it just before the change controls the trigger (Gustha's Scepter).
                val controllerId = when (pattern.direction) {
                    com.wingedsheep.sdk.scripting.ControlChangeDirection.GAINED -> event.newControllerId
                    com.wingedsheep.sdk.scripting.ControlChangeDirection.LOST -> event.oldControllerId
                }
                if (pattern.requireOpponent && event.newControllerId !in state.getOpponents(event.oldControllerId)) continue
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = entityId,
                        sourceName = cardComponent.name,
                        controllerId = controllerId,
                        triggerContext = TriggerContext(
                            triggeringEntityId = entityId,
                            triggeringPlayerId = event.newControllerId
                        )
                    )
                )
            }
        }
    }

    /** The control-change half of a trigger, alone or inside `Triggers.or`. */
    private fun controlChangeAtoms(pattern: EventPattern): List<EventPattern.ControlChangeEvent> = when (pattern) {
        is EventPattern.ControlChangeEvent -> listOf(pattern)
        is EventPattern.AnyOf -> pattern.events.flatMap(::controlChangeAtoms)
        else -> emptyList()
    }

    /**
     * Detect resident "whenever an opponent gains control of a permanent from you" triggers
     * (Zidane, Tantalus Thief) — [EventPattern.ControlChangeEvent] with
     * [ControlChangeDirection.LOST], `requireOpponent = true`, and [TriggerBinding.ANY].
     *
     * Unlike [detectControlChangeTriggers], the ability does not live on the permanent whose control
     * changed: it lives on any battlefield permanent the *old* controller controlled immediately
     * before this event (look-back-in-time, CR 603.10), including that very permanent when it is the
     * ability's own source. The trigger fires once per opponent-gain and belongs to the old
     * controller (so a stolen permanent still produces its payoff for the player it was taken from).
     */
    private fun detectOpponentGainsControlTriggers(
        state: GameState,
        statics: BattlefieldStaticsIndex,
        event: ControlChangedEvent,
        triggers: MutableList<PendingTrigger>
    ) {
        val oldController = event.oldControllerId
        val newController = event.newControllerId
        if (oldController == newController) return
        // "an opponent" — team-aware (CR 810): a teammate gaining control does not trigger.
        if (newController !in state.getOpponents(oldController)) return

        for (holderId in state.getBattlefield()) {
            val container = state.getEntity(holderId) ?: continue
            val cardComponent = container.get<CardComponent>() ?: continue

            // The ability's controller as of immediately before the event: for the permanent that
            // just changed control that is the *old* controller; every other permanent is unaffected
            // by this single-permanent control change.
            val holderControllerBefore =
                if (holderId == event.permanentId) oldController
                else state.projectedState.getController(holderId)
            if (holderControllerBefore != oldController) continue

            val abilities = abilityResolver.getTriggeredAbilities(holderId, cardComponent.cardDefinitionId, state, statics)
            for (ability in abilities) {
                val controlTrigger = ability.trigger as? EventPattern.ControlChangeEvent ?: continue
                if (controlTrigger.direction != com.wingedsheep.sdk.scripting.ControlChangeDirection.LOST) continue
                if (!controlTrigger.requireOpponent) continue
                if (ability.binding != TriggerBinding.ANY) continue
                triggers.add(
                    PendingTrigger(
                        ability = ability,
                        sourceId = holderId,
                        sourceName = cardComponent.name,
                        controllerId = oldController,
                        triggerContext = TriggerContext(
                            triggeringEntityId = event.permanentId,
                            triggeringPlayerId = newController
                        )
                    )
                )
            }
        }
    }

    private companion object {
        /**
         * Every non-battlefield zone an ability can declare in `activeZones` (CR 113.6b). All three
         * are per-player zones keyed the same way, so one indexing loop covers them.
         */
        val NON_BATTLEFIELD_ACTIVE_ZONES = listOf(Zone.GRAVEYARD, Zone.EXILE, Zone.COMMAND)
    }
}

/**
 * Whether [trigger] is an enters-the-battlefield shape — the only triggers a permanent entering
 * causes (a [com.wingedsheep.sdk.scripting.EventPattern.ZoneChangeEvent] to the battlefield, or a
 * "one or more permanents entered" batch). Leaves/attack/etc. triggers never count, even if their
 * context entity happens to have entered in the same batch. Shared by Torpor Orb's suppression and
 * the Strict Proctor entry-cause stamp (through [PendingTrigger.isEntryCaused], which also covers a
 * `Triggers.or` trigger that fired through its enters atom).
 */
internal fun isEntersBattlefieldTrigger(trigger: com.wingedsheep.sdk.scripting.EventPattern): Boolean = when (trigger) {
    is com.wingedsheep.sdk.scripting.EventPattern.ZoneChangeEvent -> trigger.to == Zone.BATTLEFIELD
    is com.wingedsheep.sdk.scripting.EventPattern.PermanentsEnteredEvent -> true
    else -> false
}
