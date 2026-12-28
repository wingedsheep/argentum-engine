package com.wingedsheep.engine.handlers.effects

import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.PhasedInEvent
import com.wingedsheep.engine.state.components.battlefield.PhaseInLock
import com.wingedsheep.engine.state.components.battlefield.PhasedOutComponent
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.engine.core.CardEntityFactory
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.VariantDeckEvent
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.VariantEventKind

/** Hidden Attraction decks never enter the library or the public command-zone pile. */
object AttractionService {
    fun open(state: GameState, player: EntityId, zones: ZoneTransitionService): EffectResult {
        val deck = state.attractionDecks[player].orEmpty()
        val top = deck.firstOrNull() ?: return EffectResult.success(state)
        val definition = zones.cardRegistry.requireCard(top.name)
        val (id, allocated) = state.newEntity()
        val command = ZoneKey(player, Zone.COMMAND)
        val revealed = allocated.copy(attractionDecks = state.attractionDecks + (player to deck.drop(1)))
            .withEntity(id, CardEntityFactory.create(definition, player, top.printing))
            .addToZone(command, id)
        val moved = zones.moveToZone(revealed, id, Zone.BATTLEFIELD, ZoneEntryOptions(controllerId = player), command)
        if (moved.actualDestination != Zone.BATTLEFIELD) return EffectResult.success(moved.state, moved.events)
        val opened = VariantDeckEvent(player, VariantEventKind.OPEN, id, definition.name)
        return EffectResult.success(moved.state, moved.events + opened)
    }

    fun controlled(state: GameState, player: EntityId): List<EntityId> =
        state.controlledBattlefield(player).filter { state.projectedState.hasSubtype(it, "Attraction") }

    fun matching(state: GameState, player: EntityId, result: Int): List<EntityId> =
        controlled(state, player).filter { id ->
            result in state.getEntity(id)?.get<CardComponent>()?.attractionLights.orEmpty()
        }

    fun recordVisit(state: GameState, player: EntityId, visited: List<EntityId>): GameState {
        if (visited.isEmpty()) return state
        val counts = state.attractionsVisitedThisTurn
        return state.copy(attractionsVisitedThisTurn = counts + (player to (counts.getOrDefault(player, 0) + visited.size)))
    }

    /** Durations expire on the result itself, before responses or another roll. */
    fun expireAfterRoll(state: GameState, player: EntityId, result: Int, visitRoll: Boolean): EffectResult {
        var current = state
        val events = mutableListOf<GameEvent>()
        fun ends(duration: Duration) = duration is Duration.EndOfTurnOrDieResult && duration.result == result
        if (state.floatingEffects.any { ends(it.duration) }) {
            current = state.copy(floatingEffects = state.floatingEffects.filterNot { ends(it.duration) })
        }
        if (visitRoll) {
            for (id in current.allBattlefieldEntities()) {
                val card = current.getEntity(id) ?: continue
                val lock = card.get<PhasedOutComponent>()?.phaseInLock as? PhaseInLock.UntilVisitRoll ?: continue
                if (lock.controllerId != player || result > lock.atMost) continue
                current = current.updateEntity(id) { it.without<PhasedOutComponent>() }
                events += PhasedInEvent(id, card.get<CardComponent>()?.name ?: "Permanent")
            }
        }
        return EffectResult.success(current, events)
    }

    fun visitEvents(state: GameState, player: EntityId, visited: List<EntityId>) = visited.map { id ->
        VariantDeckEvent(player, VariantEventKind.VISIT, id, state.getEntity(id)?.get<CardComponent>()?.name)
    }
}
