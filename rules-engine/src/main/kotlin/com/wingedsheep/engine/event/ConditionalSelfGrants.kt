package com.wingedsheep.engine.event

import com.wingedsheep.engine.core.BecomesTargetEvent
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.token.TokenEntryGroups
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.ClassLevelComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.engine.state.components.identity.withTextChangesOf
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.filters.unified.Scope
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.applyTextReplacement

/**
 * "This creature has '<triggered ability>' as long as <condition>" — a [Scope.Self]
 * [GrantTriggeredAbility] wrapped in a [ConditionalStaticAbility] on the permanent's own definition.
 *
 * Live, the condition is evaluated with the permanent as its source each time triggers are computed
 * ([TriggerAbilityResolver]). A leaves-the-battlefield ability can't be read that way: CR 603.10a
 * looks back in time, so whether the permanent *had* the granted "when this creature dies" is
 * decided by the game state immediately before the event — by trigger time the permanent is gone
 * and has no controller to evaluate against, and anything that left alongside it (Oculus Whelp's
 * transformed permanent dying in the same wipe) has left too. [ZoneTransitionService] therefore
 * freezes [activeIds] onto the exit snapshot — taken before the whole batch moves when several
 * objects leave as one event ([LookBackGrants.frozen], carried in as `ZoneEntryOptions.lookBackGrants`) —
 * and the dies / leaves detectors read the abilities back with [byIds].
 *
 * Entering and becoming a target don't look back, but they are judged by the state right after the
 * event (CR 603.10), and triggers are only detected once the whole action is over. Those events carry
 * the grants every permanent had at that moment ([freeze], [asTargetsWereChosen]).
 */
internal object ConditionalSelfGrants {

    /** The conditional self-granted triggered abilities of [entityId] whose condition holds in [state], both with its [text] changes. */
    fun active(
        state: GameState,
        entityId: EntityId,
        cardRegistry: CardRegistry,
        conditionEvaluator: ConditionEvaluator,
        text: TextReplacer? = TextChanges.of(state, entityId),
    ): List<TriggeredAbility> {
        val container = state.getEntity(entityId) ?: return emptyList()
        if (container.has<FaceDownComponent>()) return emptyList()
        val card = container.get<CardComponent>() ?: return emptyList()
        val cardDef = cardRegistry.getCard(card.cardDefinitionId) ?: return emptyList()
        val classLevel = container.get<ClassLevelComponent>()?.currentLevel
        val controllerId = state.projectedState.getController(entityId) ?: return emptyList()
        val context = EffectContext(sourceId = entityId, controllerId = controllerId)
        return cardDef.script.effectiveStaticAbilities(classLevel).applyTextReplacement(text).mapNotNull { ability ->
            val conditional = ability as? ConditionalStaticAbility ?: return@mapNotNull null
            val grant = conditional.ability as? GrantTriggeredAbility ?: return@mapNotNull null
            if (grant.filter.scope !is Scope.Self) return@mapNotNull null
            grant.ability.takeIf { conditionEvaluator.evaluate(state, conditional.condition, context) }
        }
    }

    /** [active], reduced to the ability ids a snapshot can carry. */
    fun activeIds(
        state: GameState,
        entityId: EntityId,
        cardRegistry: CardRegistry,
        conditionEvaluator: ConditionEvaluator,
    ): List<AbilityId> = active(state, entityId, cardRegistry, conditionEvaluator).map { it.id }

    /** The conditional self-granted triggered abilities of [cardDefinitionId] named by [ids], with the permanent's [text] changes. */
    fun byIds(
        cardDefinitionId: String,
        ids: List<AbilityId>,
        cardRegistry: CardRegistry,
        text: TextReplacer?,
    ): List<TriggeredAbility> {
        if (ids.isEmpty()) return emptyList()
        val cardDef = cardRegistry.getCard(cardDefinitionId) ?: return emptyList()
        // Every class level: the frozen ids were already filtered by the level the permanent had.
        return cardDef.script.effectiveStaticAbilities(Int.MAX_VALUE).mapNotNull { ability ->
            val grant = (ability as? ConditionalStaticAbility)?.ability as? GrantTriggeredAbility
            grant?.ability?.takeIf { it.id in ids }
        }.applyTextReplacement(text)
    }

    /**
     * Which of a permanent's conditional self-grants one kind of event is judged by. A trigger
     * naming several events (`Triggers.or`) is covered by each kind it has an atom of.
     */
    enum class Kind(private val coversAtom: (EventPattern) -> Boolean) {
        /** Something leaves the battlefield: judged by the state before it (CR 603.10a). */
        DEPARTURE({ battlefieldExitAtoms(it).isNotEmpty() }),

        /** Something enters: judged by the state right after it (CR 603.6a, 603.10). */
        ENTRY(::isEntersBattlefieldTrigger),

        /** Something becomes a target: judged as targets are chosen, before costs (CR 601.2c, 601.2h). */
        TARGETED({ it is EventPattern.BecomesTargetEvent });

        fun covers(trigger: EventPattern): Boolean =
            if (trigger is EventPattern.AnyOf) trigger.events.any(::covers) else coversAtom(trigger)
    }

    /** The conditional self-grants [event] froze and the kind they are of, or null to read them live. */
    fun frozenBy(event: GameEvent): Pair<Kind, Map<EntityId, List<AbilityId>>>? = when {
        event is ZoneChangeEvent && event.isBattlefieldDeparture ->
            event.lastKnown?.lookBackGrants?.observerSelfGrantIds?.let { Kind.DEPARTURE to it }
        event is ZoneChangeEvent -> event.selfGrantsAtEvent?.let { Kind.ENTRY to it }
        event is BecomesTargetEvent -> event.selfGrantsAtEvent?.let { Kind.TARGETED to it }
        else -> null
    }?.takeIf { it.second.isNotEmpty() }

    /**
     * [events] with every entry and becomes-target event that isn't frozen yet judged by [state],
     * the state right after the instruction that caused them: abilities are only looked up once the
     * whole action is over, when a later instruction, or the resolved spell itself going to the
     * graveyard, may have changed what a condition counts.
     *
     * Instructions nest, and each level hands its events on, so the innermost must win. It therefore
     * also freezes "no permanent had one" (an empty map), which an enclosing level leaves alone.
     * The tokens one instruction creates enter at once, so while more of them may come the entries of
     * the first are left alone, for the level that ends the event.
     */
    fun freeze(
        events: List<GameEvent>,
        state: GameState,
        cardRegistry: CardRegistry,
        conditionEvaluator: ConditionEvaluator,
    ): List<GameEvent> {
        fun GameEvent.unfrozenEntry() = this is ZoneChangeEvent && toZone == Zone.BATTLEFIELD &&
            fromZone != Zone.BATTLEFIELD && selfGrantsAtEvent == null && !TokenEntryGroups.isOpenEntry(state, this)
        fun GameEvent.unfrozenTargeting() = this is BecomesTargetEvent && selfGrantsAtEvent == null
        if (events.none { it.unfrozenEntry() || it.unfrozenTargeting() }) return events
        val entry by lazy { observers(state, cardRegistry, conditionEvaluator, Kind.ENTRY) }
        val targeted by lazy { observers(state, cardRegistry, conditionEvaluator, Kind.TARGETED) }
        return events.map {
            when {
                it is ZoneChangeEvent && it.unfrozenEntry() -> it.copy(selfGrantsAtEvent = entry)
                it is BecomesTargetEvent && it.unfrozenTargeting() -> it.copy(selfGrantsAtEvent = targeted)
                else -> it
            }
        }
    }

    /**
     * The becomes-target self-grants as the targets of the spell [castCardId] (null for an ability)
     * were chosen. [state] is the one the cast started from: the card has already moved to the stack
     * by then (CR 601.2a), but nothing has been paid (CR 601.2h).
     */
    fun asTargetsWereChosen(
        state: GameState,
        castCardId: EntityId?,
        cardRegistry: CardRegistry,
        conditionEvaluator: ConditionEvaluator,
    ): Map<EntityId, List<AbilityId>> {
        val zone = castCardId?.let(state::logicalZone)?.takeIf { castCardId in state.getZone(it) }
        val announced = if (zone == null) state else state.removeFromZone(zone, castCardId)
        return observers(announced, cardRegistry, conditionEvaluator, Kind.TARGETED)
    }

    /**
     * The conditional self-granted abilities of [kind] every permanent on the battlefield had in
     * [state], keyed by permanent — including the permanents that have such a grant but whose
     * condition doesn't hold (an empty list). Frozen onto the event that is judged by [state]:
     *
     * - a departure, on its snapshot as [LookBackGrants.observerSelfGrantIds], so a source that
     *   *stays* on the battlefield is judged by the state before the event too (CR 603.10a): Relic
     *   Vial still sees the death of the only Cleric that switched its ability on, and a grant whose
     *   condition only the departure itself makes true (a card hitting the graveyard) doesn't see it.
     * - an entry or a becomes-target event, as its `selfGrantsAtEvent` ([freeze]).
     */
    fun observers(
        state: GameState,
        cardRegistry: CardRegistry,
        conditionEvaluator: ConditionEvaluator,
        kind: Kind = Kind.DEPARTURE,
    ): Map<EntityId, List<AbilityId>> = buildMap {
        for (entityId in state.getBattlefield()) {
            val container = state.getEntity(entityId) ?: continue
            val card = container.get<CardComponent>() ?: continue
            val cardDef = cardRegistry.getCard(card.cardDefinitionId) ?: continue
            val classLevel = container.get<ClassLevelComponent>()?.currentLevel
            val grants = selfGrants(cardDef.script.effectiveStaticAbilities(classLevel).withTextChangesOf(state, entityId), kind)
            if (grants.isEmpty()) continue
            // A face-down permanent, or one that lost all its abilities, has no grant to judge.
            if (container.has<FaceDownComponent>() || state.projectedState.hasLostAllAbilities(entityId)) continue
            val controllerId = state.projectedState.getController(entityId) ?: continue
            val context = EffectContext(sourceId = entityId, controllerId = controllerId)
            put(entityId, grants.filter { (condition, _) -> conditionEvaluator.evaluate(state, condition, context) }
                .map { (_, ability) -> ability.id })
        }
    }

    private fun selfGrants(statics: List<StaticAbility>, kind: Kind): List<Pair<Condition, TriggeredAbility>> =
        statics.mapNotNull { ability ->
            val conditional = ability as? ConditionalStaticAbility ?: return@mapNotNull null
            val grant = conditional.ability as? GrantTriggeredAbility ?: return@mapNotNull null
            if (grant.filter.scope is Scope.Self && kind.covers(grant.ability.trigger)) conditional.condition to grant.ability
            else null
        }

    /**
     * [abilities] — the triggered abilities a permanent on the battlefield has now — with its
     * conditional self-granted abilities of [kind] replaced by the ones it had at the event
     * ([frozenIds], from [observers]).
     */
    fun lookBack(
        abilities: List<TriggeredAbility>,
        cardDefinitionId: String,
        frozenIds: List<AbilityId>,
        cardRegistry: CardRegistry,
        kind: Kind = Kind.DEPARTURE,
        textChanges: TextReplacer? = null,
    ): List<TriggeredAbility> {
        val cardDef = cardRegistry.getCard(cardDefinitionId) ?: return abilities
        val grants = selfGrants(cardDef.script.effectiveStaticAbilities(Int.MAX_VALUE), kind).map { it.second }
        val grantIds = grants.mapTo(HashSet()) { it.id }
        val liveIds = abilities.mapTo(HashSet()) { it.id }
        // One it still has stays the instance it has now, which already reads its changed text.
        return abilities.filter { it.id !in grantIds || it.id in frozenIds } +
            grants.filter { it.id in frozenIds && it.id !in liveIds }.applyTextReplacement(textChanges)
    }

    /** Whether the permanent [observerId], which has [ability] in some state, had it when [event] happened. */
    fun hadAt(
        event: GameEvent,
        observerId: EntityId,
        ability: TriggeredAbility,
        cardDefinitionId: String,
        cardRegistry: CardRegistry,
    ): Boolean {
        val (kind, observers) = frozenBy(event) ?: return true
        val frozen = observers[observerId] ?: return true
        return lookBack(listOf(ability), cardDefinitionId, frozen, cardRegistry, kind).any { it.id == ability.id }
    }
}
