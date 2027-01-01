package com.wingedsheep.engine.mechanics.sba.player

import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.handlers.effects.ZoneTransitionResult
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.mechanics.sba.SbaOrder
import com.wingedsheep.engine.mechanics.sba.StateBasedActionCheck
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.player.PlayerLeftGameComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId

/**
 * CR 800.4c: when the effect lending a permanent to a player still in the game ends and the player
 * who controls it by default has left, it is exiled. Not a state-based action, so it comes before
 * them, at the first settle point after the effect ended.
 */
class DepartedControllerCheck(private val zones: ZoneTransitionService) : StateBasedActionCheck {
    override val name = "800.4c Departed Controller"
    override val order = SbaOrder.DEPARTED_CONTROLLER

    override fun check(state: GameState): ExecutionResult {
        val departed = state.turnOrder.filter { state.getEntity(it)?.has<PlayerLeftGameComponent>() == true }
        if (departed.isEmpty() || state.gameOver || state.activeTeams.size <= 1) return ExecutionResult.success(state)
        val exiled = exileControlledBy(zones, state, departed.toSet())
        return ExecutionResult.success(exiled.state, exiled.events)
    }

    companion object {
        /**
         * Exile the permanents [departed] players control by default and nobody else has borrowed.
         * One they control only through an effect isn't theirs to lose: the effect ends instead.
         */
        fun exileControlledBy(
            zones: ZoneTransitionService,
            state: GameState,
            departed: Set<EntityId>,
        ): ZoneTransitionResult {
            val left = state.getBattlefield().filter {
                state.getEntity(it)?.get<ControllerComponent>()?.playerId in departed &&
                    state.projectedState.getController(it) in departed
            }
            if (left.isEmpty()) return ZoneTransitionResult(state, emptyList())
            return zones.moveToZoneBatch(state, left, Zone.EXILE)
        }
    }
}
