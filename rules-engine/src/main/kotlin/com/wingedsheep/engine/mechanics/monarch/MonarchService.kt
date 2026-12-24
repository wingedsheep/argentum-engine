package com.wingedsheep.engine.mechanics.monarch

import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.MonarchChangedEvent
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.core.PlayerDesignation
import com.wingedsheep.sdk.model.EntityId

/**
 * The single writer of [GameState.monarch] (CR 725, "The Monarch").
 *
 * Three callers move the title, and they all come through [become] so the CR 725.3 hand-off — the
 * old monarch stops being it as the new one starts — can't be done half-way:
 *
 * - [com.wingedsheep.engine.handlers.effects.player.TakeDesignationExecutor], for "you become the
 *   monarch" and the inherent combat-damage steal (CR 725.2), which is that same effect;
 * - [onPlayerLeft], the CR 725.4 hand-off when the monarch leaves the game.
 *
 * The two inherent triggered abilities themselves live in
 * [com.wingedsheep.engine.event.MonarchAbilities].
 */
object MonarchService {

    /** Log/stack label for the sourceless monarch abilities and the leave-the-game hand-off. */
    const val SOURCE_NAME: String = "The Monarch"

    /** Moves the title and ends what lasted only while the old monarch held it. */
    private fun GameState.handOff(change: MonarchChangedEvent): Pair<GameState, List<GameEvent>> {
        val (after, ended) = DesignationDurations.endOnHandOff(
            this, copy(monarch = change.newMonarchId), PlayerDesignation.MONARCH
        )
        return after.returnWhatWaitedForMonarch(change.newMonarchId) to listOf(change) + ended
    }

    /**
     * "Exile it until an opponent becomes the monarch" ends (Palace Jailer). The card comes back before
     * anything else happens, as the rest of the event that changed the monarch, not off the stack.
     */
    private fun GameState.returnWhatWaitedForMonarch(monarch: EntityId?): GameState {
        if (monarch == null || zoneReturns.isEmpty()) return this
        val due = zoneReturns.filter { it.untilMonarchOpposes?.let { you -> isOpponentOf(you, monarch) } == true }
        if (due.isEmpty()) return this
        val riders = due.mapNotNull { entry ->
            val id = entry.movedObject.entityId
            val card = getEntity(id)?.takeIf { isCurrentObject(entry.movedObject) } ?: return@mapNotNull null
            if (card.has<com.wingedsheep.engine.state.components.identity.TokenComponent>()) return@mapNotNull null
            val owner = card.get<com.wingedsheep.engine.state.components.identity.CardComponent>()?.ownerId ?: return@mapNotNull null
            com.wingedsheep.engine.replacement.PendingReplacementRider(
                effect = com.wingedsheep.sdk.scripting.effects.MoveToZoneEffect(
                    target = com.wingedsheep.sdk.scripting.targets.EffectTarget.TriggeringEntity,
                    destination = entry.previousZone, fromZone = logicalZone(id)?.zoneType,
                ),
                hostId = id, controllerId = owner, subjectId = id,
            )
        }
        return copy(zoneReturns = zoneReturns - due.toSet(), pendingReplacementRiders = pendingReplacementRiders + riders)
    }

    /**
     * Make [playerId] the monarch (CR 725.3). A player who already is the monarch stays it with no
     * event — nothing changed, so nothing should trigger or animate.
     */
    fun become(state: GameState, playerId: EntityId, sourceName: String): Pair<GameState, List<GameEvent>> {
        if (playerId in state.barredFromMonarchThisTurn) return state to emptyList()
        val previous = state.monarch
        if (previous == playerId) return state to emptyList()
        return state.handOff(MonarchChangedEvent(previousMonarchId = previous, newMonarchId = playerId, sourceName = sourceName))
    }

    /**
     * CR 725.4 — if the monarch leaves the game, the active player becomes the monarch at the same
     * time; if the active player is leaving too (or there is none), the next player in turn order
     * does; if nobody still in the game can, the game continues with no monarch.
     *
     * Called by the leave-the-game processor once [leaver] is already marked as lost, so
     * [GameState.activePlayers] no longer contains them (nor anyone else who lost alongside them).
     */
    fun onPlayerLeft(state: GameState, leaver: EntityId): Pair<GameState, List<GameEvent>> {
        if (state.monarch != leaver) return state to emptyList()
        val successor = DesignationSuccession.successor(state)
        return state.handOff(MonarchChangedEvent(previousMonarchId = leaver, newMonarchId = successor, sourceName = SOURCE_NAME))
    }
}
