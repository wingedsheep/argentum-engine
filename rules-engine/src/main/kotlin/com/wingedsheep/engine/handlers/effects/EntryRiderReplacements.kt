package com.wingedsheep.engine.handlers.effects

import com.wingedsheep.engine.state.components.identity.entryReplacements
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.replacement.PendingReplacementRider
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.ReplacementEffectSourceComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.engine.state.components.battlefield.chosenCreatureRef
import com.wingedsheep.sdk.scripting.PutOntoBattlefieldThen
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Applies [PutOntoBattlefieldThen] — "if a player would put a land onto the battlefield, that
 * player instead puts it onto the battlefield, then …" (Land Equilibrium) — to a permanent that has
 * just been placed on the battlefield.
 *
 * Like [EnterTappedReplacements], the replacement is stamped into its source's
 * [ReplacementEffectSourceComponent] and consulted from the battlefield whenever some *other*
 * permanent enters. The entry seams (PlayLandHandler, [ZoneTransitionService], token minting) call
 * [queue] once the entering permanent carries its controller and characteristics. The rest of the
 * replacement can ask its player a question (which land to sacrifice), which an entry seam has
 * nowhere to pause for, so it is queued as a [PendingReplacementRider]: drained at the end of the
 * putting effect, or at the settle boundary for a land play — in both cases before state-based
 * actions, trigger detection and priority, as part of the same replacement.
 */
object EntryRiderReplacements {

    /**
     * Queue the [EntersWithChoice.then] of the entering permanent's own as-enters creature choice
     * — "As Deadpool enters, you may exchange his text box and another creature's" — when a
     * creature was chosen. The pick was made before the permanent entered and is already on it;
     * what it does with the pick is the rest of that replacement, so it runs from the same queue
     * as [queue]'s riders: before state-based actions and trigger detection, so the entry's
     * "when this enters" abilities see the result. [definition] is the card the permanent entered
     * as (a copy answers the copied card's question). The two seams that record the pick call
     * this once the permanent is on the battlefield: permanent-spell resolution and the zone
     * transition for effect-moved permanents.
     */
    fun queueOwnChoiceRiders(
        state: GameState,
        enteringEntityId: EntityId,
        controllerId: EntityId,
        definition: com.wingedsheep.sdk.model.CardDefinition?,
    ): GameState {
        val container = state.getEntity(enteringEntityId) ?: return state
        if (container.chosenCreatureRef() == null) return state
        val riders = definition.entryReplacements(state, enteringEntityId)
            .filterIsInstance<EntersWithChoice>()
            .filter { it.choiceType == ChoiceType.CREATURE_ON_BATTLEFIELD }
            .mapNotNull { choice ->
                choice.then?.let {
                    PendingReplacementRider(effect = it, hostId = enteringEntityId,
                        controllerId = controllerId, subjectId = enteringEntityId)
                }
            }
        if (riders.isEmpty()) return state
        return state.copy(pendingReplacementRiders = state.pendingReplacementRiders + riders)
    }

    /**
     * Queue the entering permanent's own [com.wingedsheep.sdk.scripting.OnEnterRun] — "as this
     * enters, …" — when an effect put it onto the battlefield, a token included. The clause can ask a question and
     * may belong to one of several permanents entering at once, so it runs from the queue: after
     * the whole batch has entered, before the next instruction, state-based actions and trigger
     * detection. It runs ahead of every rider that isn't an as-enters clause: "puts it onto the
     * battlefield, then sacrifices a land" (Land Equilibrium) comes after the entry is complete.
     *
     * A permanent that would have no abilities on the battlefield has no such clause (CR 614.12;
     * Blood Moon), judged by the effects already there before this entry event.
     *
     * The clause is read off the card the permanent is on the battlefield as, so a token copy or a
     * land that entered as a copy runs the copied card's (CR 707.5). Called once per entry, with the
     * permanent in place, by the zone transition, the token path
     * ([com.wingedsheep.engine.handlers.effects.token.TokenEntryGroups.finishEntries]) and the
     * resumers that finish an entry. A land played as itself and a resolving permanent spell run
     * theirs themselves ([PermanentEntryReplacements]).
     */
    fun queueOnEnterRun(
        state: GameState,
        enteringEntityId: EntityId,
        cardRegistry: com.wingedsheep.engine.registry.CardRegistry,
        predicateEvaluator: PredicateEvaluator,
    ): GameState {
        val container = state.getEntity(enteringEntityId) ?: return state
        val card = container.get<CardComponent>() ?: return state
        val definition = cardRegistry.getCard(card.cardDefinitionId)
        val onEnter = PermanentEntryReplacements.onEnterRunEffectFor(definition, state, enteringEntityId) ?: return state
        val controllerId = container.get<ControllerComponent>()?.playerId ?: card.ownerId ?: return state
        if (EntryCharacteristics.wouldLoseAllAbilities(
                withoutEntering(state, enteringEntityId), enteringEntityId, controllerId, cardRegistry, predicateEvaluator)
        ) return state
        val rider = PendingReplacementRider(
            effect = onEnter.effect, hostId = enteringEntityId, controllerId = controllerId,
            subjectId = enteringEntityId, asEnters = true)
        val (asEnters, rest) = state.pendingReplacementRiders.partition { it.asEnters }
        return state.copy(pendingReplacementRiders = asEnters + rider + rest)
    }

    /**
     * Queue the rider of every [PutOntoBattlefieldThen] on the battlefield that applies to
     * [enteringEntityId], put there by [putterId].
     *
     * The putter and condition gates read the board as it was *before* the entry — "an opponent who
     * controls at least as many lands as you do would put a land" is asked before the land arrives —
     * by evaluating them against [state] with the entering permanent taken off the battlefield.
     * The filter reads the entering permanent as it is entering (its controller and face).
     *
     * [predicateEvaluator] may be built without a card registry (the entry tracker has none), so a
     * filter or gate that reads a printed script — rather than components, counts and projected
     * characteristics — fails closed here.
     */
    fun queue(
        state: GameState,
        enteringEntityId: EntityId,
        putterId: EntityId,
        predicateEvaluator: PredicateEvaluator
    ): GameState {
        var riders: List<PendingReplacementRider>? = null
        for (sourceId in state.getBattlefield()) {
            if (sourceId == enteringEntityId) continue
            val container = state.getEntity(sourceId) ?: continue
            val replacements = state.activeReplacementSource(sourceId) ?: continue
            val sourceControllerId = state.projectedState.getController(sourceId) ?: continue
            for (effect in replacements.replacementEffects) {
                if (effect !is PutOntoBattlefieldThen) continue
                if (!matchesPutter(state, effect.putter, putterId, sourceControllerId)) continue
                if (!matchesEnterFilter(effect.appliesTo, enteringEntityId, sourceId, sourceControllerId, state, predicateEvaluator)) continue
                val gate = effect.condition
                if (gate != null) {
                    val context = EffectContext(
                        sourceId = sourceId,
                        controllerId = sourceControllerId,
                        triggeringPlayerId = putterId,
                    )
                    if (!predicateEvaluator.conditions.evaluate(withoutEntering(state, enteringEntityId), gate, context)) continue
                }
                riders = (riders ?: emptyList()) + PendingReplacementRider(
                    effect = effect.effect,
                    hostId = sourceId,
                    controllerId = sourceControllerId,
                    subjectId = putterId
                )
            }
        }
        return riders?.let { state.copy(pendingReplacementRiders = state.pendingReplacementRiders + it) } ?: state
    }

    /** Whether [putterId] is the [putter] relation to the replacement's controller (CR 102.3 opponents). */
    private fun matchesPutter(state: GameState, putter: Player, putterId: EntityId, sourceControllerId: EntityId): Boolean =
        when (putter) {
            Player.You -> putterId == sourceControllerId
            Player.EachOpponent -> state.isOpponentOf(putterId, sourceControllerId)
            Player.Each, Player.Any -> true
            else -> false
        }

    /**
     * [state] as it was before the entry event that brought [entityId], for what is judged then:
     * without it, and without every permanent entering in the same simultaneous event (two lands
     * fetched by one search arrive together, so neither is on the board when the other would enter).
     */
    private fun withoutEntering(state: GameState, entityId: EntityId): GameState {
        val entering = PermanentEntryReplacements.enteredTogether(state, entityId)
        return state.copy(zones = state.zones.mapValues { (key: ZoneKey, ids) ->
            if (key.zoneType == Zone.BATTLEFIELD && ids.any { it in entering }) ids - entering else ids
        })
    }

    private fun matchesEnterFilter(
        event: EventPattern,
        enteringEntityId: EntityId,
        replacementSourceId: EntityId,
        sourceControllerId: EntityId,
        state: GameState,
        predicateEvaluator: PredicateEvaluator
    ): Boolean {
        if (event !is EventPattern.ZoneChangeEvent) return false
        if (event.to != Zone.BATTLEFIELD) return false
        val predicateContext = PredicateContext(sourceId = replacementSourceId, controllerId = sourceControllerId)
        return predicateEvaluator.matches(state, state.projectedState, enteringEntityId, event.filter, predicateContext)
    }
}
