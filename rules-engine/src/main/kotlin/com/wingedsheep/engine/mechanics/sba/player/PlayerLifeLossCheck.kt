package com.wingedsheep.engine.mechanics.sba.player

import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.GameEndReason
import com.wingedsheep.engine.mechanics.ControllerGrants
import com.wingedsheep.engine.mechanics.sba.SbaOrder
import com.wingedsheep.engine.mechanics.sba.StateBasedActionCheck
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.GrantsCantLoseGameComponent
import com.wingedsheep.engine.state.components.battlefield.GrantsCantLoseGameFromLifeComponent
import com.wingedsheep.engine.state.components.battlefield.GrantsCantWinGameComponent
import com.wingedsheep.engine.state.components.identity.LifeTotalComponent
import com.wingedsheep.engine.state.components.player.LossReason
import com.wingedsheep.engine.state.components.player.PlayerLostComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GrantCantLoseGame
import com.wingedsheep.sdk.scripting.GrantCantWinGame
import com.wingedsheep.sdk.scripting.references.Player

/**
 * 704.5a - A player with 0 or less life loses the game.
 */
class PlayerLifeLossCheck(
    private val predicateEvaluator: PredicateEvaluator
) : StateBasedActionCheck {
    override val name = "704.5a Player Life Loss"
    override val order = SbaOrder.PLAYER_LIFE_LOSS

    override fun check(state: GameState): ExecutionResult {
        if (state.gameOver) return ExecutionResult.success(state)

        var newState = state
        val events = mutableListOf<com.wingedsheep.engine.core.GameEvent>()

        for (playerId in state.turnOrder) {
            val container = state.getEntity(playerId) ?: continue
            if (container.has<PlayerLostComponent>()) continue
            // Narrow "don't lose for 0 or less life" (Marina Vendrell's Grimoire) — 704.5a only.
            if (playerCantLoseGameFromLife(state, playerId, predicateEvaluator = predicateEvaluator)) continue

            // Presence guard stays per-player; the value is the team's shared total (CR 810.9c).
            // Reading through the resolver means every member of a 0-life team is marked in this
            // same pass — the principled single team-loss check is Phase 3.
            if (container.get<LifeTotalComponent>() == null) continue
            if (state.lifeTotal(playerId) <= 0) {
                val (lost, lossEvents) = GameLoss.lose(
                    newState, playerId, LossReason.LIFE_ZERO, GameEndReason.LIFE_ZERO, predicateEvaluator)
                newState = lost
                events.addAll(lossEvents)
            }
        }

        return ExecutionResult.success(newState, events)
    }
}

internal fun playerCantLoseGame(state: GameState, playerId: EntityId, predicateEvaluator: PredicateEvaluator): Boolean {
    val reach = GameOutcomeReach(state, playerId)
    return ControllerGrants.anyGrantingWhere<GrantsCantLoseGameComponent>(state, predicateEvaluator = predicateEvaluator) { marker, controller ->
        reach.covers(marker.affected, controller)
    } ||
        ControllerGrants.anyHoldingProjectedWhere<GrantCantLoseGame>(state) { ability, controller -> reach.covers(ability.affected, controller) } ||
        ControllerGrants.anyEmblemGrantingWhere<GrantCantLoseGame>(state, predicateEvaluator = predicateEvaluator) { ability, controller ->
            reach.covers(ability.affected, controller)
        } ||
        ControllerGrants.anyPlayerHoldingWhere<GrantCantLoseGame>(state) { ability, holder -> reach.covers(ability.affected, holder) }
}

/**
 * Who a "[affected] can't lose / can't win the game" grant controlled by `controller` reaches, seen
 * from [playerId]: `Player.You` reaches the controller, `Player.EachOpponent` the controller's
 * opponents.
 *
 * CR 810.8a — "if an effect says that a player can't lose [win] the game, that player's team can't
 * lose [win]": where players win and lose as a team (2HG), a "you" grant controlled by any teammate
 * reaches the whole team. In Team vs. Team (CR 808) and non-team games it reaches its controller
 * only. [GameState.getOpponents] is team-aware, so a teammate's permanent never counts as an
 * opponent's.
 */
private class GameOutcomeReach(state: GameState, playerId: EntityId) {
    private val team = (if (state.format.playersWinLoseAsTeam) state.teamOf(playerId) else listOf(playerId)).toHashSet()
    private val opponents = state.getOpponents(playerId).toHashSet()

    fun covers(affected: Player, controller: EntityId): Boolean = when (affected) {
        is Player.You -> controller in team
        is Player.EachOpponent -> controller in opponents
        else -> false
    }
}

/**
 * Narrow sibling of [playerCantLoseGame]: true when [playerId] — or, where players win and lose
 * as a team, a teammate — controls a permanent granting "you don't lose the game for having 0 or
 * less life" (Transcendence, Marina Vendrell's Grimoire). Consulted only by the 704.5a life-loss
 * check, so poison / empty-library / effect losses are unaffected.
 *
 * The team reach is CR 810.8a's own example: a Two-Headed Giant team at 0 or less life with
 * Transcendence on one head doesn't lose. The life total is the team's (810.4), so a grant that
 * excuses one head from the 0-life loss has to excuse the other — otherwise the unprotected head
 * is marked, TeamLossPropagationCheck drags the protected one down, and the grant did nothing.
 */
internal fun playerCantLoseGameFromLife(state: GameState, playerId: EntityId, predicateEvaluator: PredicateEvaluator): Boolean {
    val team = (if (state.format.playersWinLoseAsTeam) state.teamOf(playerId) else listOf(playerId))
        .toHashSet()
    return ControllerGrants.anyGranting<GrantsCantLoseGameFromLifeComponent>(state, predicateEvaluator = predicateEvaluator) { it in team }
}

/**
 * True when [playerId] can't win the game: a permanent, emblem or player-held grant (Angel's Grace) grants "your opponents can't win
 * the game" from one of its opponents (Platinum Angel, Herald of Eternal Dawn), or "you can't win
 * the game" from [playerId] or — where players win and lose as a team — a teammate (Abyssal
 * Persecutor). Consulted by the win path so an effect that would make [playerId] win does nothing.
 */
internal fun playerCantWinGame(state: GameState, playerId: EntityId, predicateEvaluator: PredicateEvaluator): Boolean {
    val reach = GameOutcomeReach(state, playerId)
    return ControllerGrants.anyGrantingWhere<GrantsCantWinGameComponent>(state, predicateEvaluator = predicateEvaluator) { marker, controller ->
        reach.covers(marker.affected, controller)
    } ||
        ControllerGrants.anyHoldingProjectedWhere<GrantCantWinGame>(state) { ability, controller -> reach.covers(ability.affected, controller) } ||
        ControllerGrants.anyEmblemGrantingWhere<GrantCantWinGame>(state, predicateEvaluator = predicateEvaluator) { ability, controller ->
            reach.covers(ability.affected, controller)
        } ||
        ControllerGrants.anyPlayerHoldingWhere<GrantCantWinGame>(state) { ability, holder -> reach.covers(ability.affected, holder) }
}
