package com.wingedsheep.engine.event

import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.durations.GrantDurationGate
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.RoomFaceStatics
import com.wingedsheep.engine.state.components.stack.EntitySnapshot
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalSourceTriggers

/**
 * Every [AdditionalSourceTriggers] doubler functioning on the battlefield (CR 603.2d "triggers an
 * additional time"), read from both places a permanent can have one:
 *
 * - **printed** — the card's script (and any unlocked Room face), the Twinflame Travelers shape;
 * - **granted** — [GameState.grantedStaticAbilities], a static a resolving effect handed to a
 *   permanent for a [com.wingedsheep.sdk.scripting.Duration] (Lwaxana Troi, Charming Guest: "for as
 *   long as Lwaxana Troi remains tapped, if a triggered ability of that creature triggers, that
 *   ability triggers an additional time"), or a token's own statics, which live there because
 *   tokens have no card definition. A granted doubler is the holder's own ability, so its filter is
 *   read relative to the holder and it lapses with its duration ([GrantDurationGate]).
 *
 * Shared by the trigger detector and the triggered-mana-ability path so the two agree on which
 * doublers exist.
 */
internal class SourceTriggerDoublers(
    private val cardRegistry: CardRegistry,
    private val predicateEvaluator: PredicateEvaluator,
    private val conditionEvaluator: ConditionEvaluator,
) {
    /** One functioning doubler: [holderId] has [ability], controlled by [controllerId]. */
    data class Doubler(
        val holderId: EntityId,
        val controllerId: EntityId,
        val ability: AdditionalSourceTriggers,
        /** What the holder last was, once it has left: a type chosen for it is read there (CR 608.2h). */
        val lastKnown: EntitySnapshot? = null,
    )

    fun collect(state: GameState): List<Doubler> {
        val projected = state.projectedState
        val doublers = mutableListOf<Doubler>()
        for (permanentId in state.getBattlefield()) {
            val container = state.getEntity(permanentId) ?: continue
            val card = container.get<CardComponent>() ?: continue
            if (container.has<FaceDownComponent>() || projected.hasLostAllAbilities(permanentId)) continue
            val controllerId = projected.getController(permanentId) ?: continue
            val cardDef = cardRegistry.getCard(card.cardDefinitionId) ?: continue
            for (ability in RoomFaceStatics.activeStaticAbilities(state, permanentId, container, cardDef)) {
                if (ability is AdditionalSourceTriggers) addIfActive(state, permanentId, controllerId, ability, doublers)
            }
        }
        if (projected.liveStaticGrants.isNotEmpty()) {
            val battlefield = state.getBattlefield().toSet()
            for (grant in projected.liveStaticGrants) {
                val ability = grant.ability as? AdditionalSourceTriggers ?: continue
                val holderId = grant.entityId
                if (holderId !in battlefield) continue
                val controllerId = projected.getController(holderId) ?: continue
                addIfActive(state, holderId, controllerId, ability, doublers)
            }
        }
        return doublers
    }

    /** The doubler [ability] made its holder on [visit], which has ended since; null if its gate was closed. */
    fun departed(state: GameState, visit: DepartedEntryObservers.Visit, ability: AdditionalSourceTriggers): Doubler? {
        val doublers = mutableListOf<Doubler>()
        addIfActive(state, visit.entityId, visit.controllerId, ability, doublers, visit.departure.lastKnown)
        return doublers.singleOrNull()
    }

    /**
     * True when [doubler] doubles a triggered ability of [triggerSourceId] controlled by [triggerControllerId].
     * A source that left after its ability triggered is judged as [departedSource], what it last was.
     */
    fun doubles(state: GameState, doubler: Doubler, triggerSourceId: EntityId, triggerControllerId: EntityId,
                cause: com.wingedsheep.sdk.scripting.AbilityTriggerCause? = null,
                departedSource: EntitySnapshot? = null): Boolean {
        if (triggerControllerId != doubler.controllerId) return false
        val ability = doubler.ability
        if (ability.cause != null && ability.cause != cause) return false
        // `alsoSource` doubles the doubler's own triggered abilities regardless of the filter — the
        // "or ~ itself" leg of "a triggered ability of ~ or an Equipment attached to it" (Cloud).
        if (ability.alsoSource && triggerSourceId == doubler.holderId) return true
        if (ability.excludeSelf && triggerSourceId == doubler.holderId) return false
        val context = PredicateContext(
            controllerId = doubler.controllerId, sourceId = doubler.holderId, lastKnownSourceSnapshot = doubler.lastKnown,
        )
        if (departedSource != null) {
            return predicateEvaluator.matchesSnapshot(state, departedSource, ability.sourceFilter, context, Zone.BATTLEFIELD)
        }
        return predicateEvaluator.matches(state, state.projectedState, triggerSourceId, ability.sourceFilter, context)
    }

    private fun addIfActive(
        state: GameState,
        holderId: EntityId,
        controllerId: EntityId,
        ability: AdditionalSourceTriggers,
        into: MutableList<Doubler>,
        lastKnown: EntitySnapshot? = null,
    ) {
        // Optional gate ("As long as Cloud is equipped, …") — evaluated against the holder.
        val gate = ability.condition
        if (gate != null && !conditionEvaluator.evaluate(
                state, gate, EffectContext(sourceId = holderId, controllerId = controllerId, lastKnownSourceSnapshot = lastKnown)
            )
        ) return
        into.add(Doubler(holderId, controllerId, ability, lastKnown))
    }
}
