package com.wingedsheep.engine.mechanics.sba.player

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.GameLossReplacementContinuation
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.replacement.ActiveReplacement
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.core.GameEndReason
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.PlayerLostEvent
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.replacement.ActiveReplacements
import com.wingedsheep.engine.replacement.PendingReplacementRider
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.player.LossReason
import com.wingedsheep.engine.state.components.player.PlayerLostComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.ReplaceGameLossWith
import com.wingedsheep.sdk.scripting.references.Player

/**
 * The single path by which a player loses the game (CR 104.3) — every state-based loss check and
 * the "loses the game" effect go through [lose], so a "can't lose the game" grant and a
 * [ReplaceGameLossWith] replacement are honoured identically however the loss comes about.
 */
internal object GameLoss {

    /**
     * Make [playerId] lose the game for [reason], unless it already lost, can't lose
     * ([playerCantLoseGame]), or the loss is replaced. A replaced loss queues the replacement's rest
     * as a [PendingReplacementRider] (run before the next state-based-action pass or instruction)
     * and the player stays in the game. While that rider is pending, any further loss of the same
     * player — or, where players lose as a team (CR 810.8a), of a teammate — is part of the same
     * replaced event and is absorbed.
     */
    fun lose(
        state: GameState,
        playerId: EntityId,
        reason: LossReason,
        endReason: GameEndReason,
        predicateEvaluator: PredicateEvaluator,
        message: String? = null
    ): Pair<GameState, List<GameEvent>> {
        val container = state.getEntity(playerId) ?: return state to emptyList()
        if (container.has<PlayerLostComponent>()) return state to emptyList()
        if (playerCantLoseGame(state, playerId, predicateEvaluator = predicateEvaluator)) return state to emptyList()

        val team = (if (state.format.playersWinLoseAsTeam) state.teamOf(playerId) else listOf(playerId)).toHashSet()
        if (state.pendingReplacementRiders.any { it.replacesGameLoss && it.subjectId in team }) {
            return state to emptyList()
        }
        replaceLoss(state, playerId, team)?.let { return it to emptyList() }

        val lost = state.updateEntity(playerId) { it.with(PlayerLostComponent(reason)) }
        return lost to listOf(PlayerLostEvent(playerId, endReason, message).capturePermanents(state, predicateEvaluator))
    }

    private fun replaceLoss(state: GameState, playerId: EntityId, team: Set<EntityId>): GameState? {
        val options = ActiveReplacements.all(state) { it is ReplaceGameLossWith }.filter { active ->
            when ((active.effect as ReplaceGameLossWith).appliesTo.player) {
                Player.Each, Player.Any -> true
                Player.You -> active.controllerId in team
                Player.EachOpponent -> state.isOpponentOf(playerId, active.controllerId)
                else -> false
            }
        }
        val first = options.firstOrNull() ?: return null
        val pending = riderFor(first, playerId).copy(lossOptions = if (options.size > 1) options else emptyList())
        val queued = state.copy(pendingReplacementRiders = state.pendingReplacementRiders + pending)
        return if (options.size == 1) spendGrant(queued, first) else queued
    }

    private fun riderFor(active: ActiveReplacement, subjectId: EntityId) = PendingReplacementRider(
        effect = (active.effect as ReplaceGameLossWith).replacementEffect,
        hostId = active.sourceId,
        controllerId = active.controllerId,
        subjectId = subjectId,
        replacesGameLoss = true,
    )

    fun ask(
        state: GameState,
        rider: PendingReplacementRider,
        events: List<GameEvent> = emptyList(),
        duringStateBasedActions: Boolean = false,
    ): ExecutionResult =
        state.suspendForDecision(
            question = { id -> ChooseOptionDecision(
                id = id,
                playerId = rider.subjectId,
                prompt = "Choose which effect replaces losing the game",
                context = DecisionContext(phase = DecisionPhase.STATE_BASED),
                options = rider.lossOptions.map { option ->
                    val name = option.sourceId.takeIf { it in state.getBattlefield() && !state.projectedState.isFaceDown(it) }
                        ?.let { state.getEntity(it)?.get<CardComponent>()?.name }
                    listOfNotNull(name, option.effect.description).joinToString(": ")
                },
                // Link duplicate permanents to their individual previews. A grant can outlive
                // its source, which may since have moved to a hidden zone.
                optionCardIds = rider.lossOptions.mapIndexedNotNull { index, option ->
                    option.sourceId.takeIf { it in state.getBattlefield() }?.let { index to listOf(it) }
                }.toMap().ifEmpty { null },
            ) },
            answer = GameLossReplacementContinuation(rider.subjectId, duringStateBasedActions),
            events = events,
        )

    fun select(state: GameState, subjectId: EntityId, index: Int): GameState? {
        val pending = state.pendingReplacementRiders.firstOrNull {
            it.subjectId == subjectId && it.lossOptions.isNotEmpty()
        } ?: return null
        val selected = pending.lossOptions.getOrNull(index) ?: return null
        val riders = state.pendingReplacementRiders.map {
            if (it === pending) riderFor(selected, subjectId) else it
        }
        return spendGrant(state.copy(pendingReplacementRiders = riders), selected)
    }

    // Simultaneous losses are absorbed by the queued rider. Only the chosen grant is spent,
    // before its instructions (such as drawing from an empty library) can cause another loss.
    private fun spendGrant(state: GameState, selected: ActiveReplacement): GameState {
        if (!selected.granted) return state
        val grant = state.grantedReplacementEffects.firstOrNull {
            it.entityId == selected.sourceId && it.controllerId == selected.controllerId &&
                it.replacement == selected.effect && it.duration is Duration.NextUse
        } ?: return state
        return state.copy(grantedReplacementEffects = state.grantedReplacementEffects - grant)
    }
}
