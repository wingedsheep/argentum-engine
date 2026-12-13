package com.wingedsheep.ai.engine.evaluation

import com.wingedsheep.ai.engine.OpponentAggregate
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.sidesFor
import com.wingedsheep.engine.event.DelayedTriggeredAbility
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.OwnerComponent
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.MoveCollectionEffect
import com.wingedsheep.sdk.scripting.effects.MoveToZoneEffect
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import kotlin.math.pow

/**
 * Cards a pending delayed trigger **puts onto the battlefield at a coming step** —
 * [com.wingedsheep.ai.engine.AiProfile.exiledPermanentsComeBack].
 *
 * "Exile target creature you control. Return it at the beginning of the next end step" (Liberate,
 * Frenetic Sliver, Astral Slide). Between the two the card sits in exile, where nothing priced it:
 * saving a creature from removal read as losing it and a card besides, so the AI let it die, and
 * sliding an opponent's creature read as removing it for good.
 *
 * Each such card is worth what it will be on arrival ([ArrivalValue]) to the player it returns to,
 * less for the time it is away ([waited]). So an undamaged creature with no entry trigger to re-buy
 * is worth less away than in play, and blinking it stays an answer, not a play of its own.
 *
 * Only unconditional, step-timed returns are read, the counterpart of `LeavesThisTurn`: a return
 * that waits on an event (an O-Ring leaving) or sits behind a condition may never come. A card that
 * is back already counts for nothing here, nor does one the trigger has lost track of (CR 400.7),
 * as far as the trigger itself records which object it means.
 */
class DueBack(private val intents: IntentCatalog) : BoardFeature {

    private val arrivals = ArrivalValue(intents)

    private data class Return(val card: EntityId, val controller: EntityId?)

    override fun score(state: GameState, projected: ProjectedState, playerId: EntityId): Double {
        if (!intents.isEnabled || state.delayedTriggers.isEmpty()) return 0.0
        val worth = worthByController(state, projected)
        if (worth.isEmpty()) return 0.0
        val sides = state.sidesFor(playerId) ?: return 0.0
        fun side(players: List<EntityId>) = players.sumOf { worth[it] ?: 0.0 }
        val mine = side(sides.mine)
        return sides.against(OpponentAggregate.THREAT) { mine - side(it) }
    }

    private fun worthByController(state: GameState, projected: ProjectedState): Map<EntityId, Double> {
        val battlefield by lazy(LazyThreadSafetyMode.NONE) { state.getBattlefield().toHashSet() }
        val counted = HashSet<EntityId>()
        val worth = HashMap<EntityId, Double>()
        for (delayed in state.delayedTriggers) {
            val turns = turnsUntil(state, delayed) ?: continue
            for ((id, controller) in returns(state, delayed, delayed.effect)) {
                val container = state.getEntity(id) ?: continue
                val card = container.get<CardComponent>() ?: continue
                if (!card.isPermanent || id in battlefield || !counted.add(id)) continue
                val to = controller ?: container.get<OwnerComponent>()?.playerId ?: card.ownerId ?: continue
                worth.merge(to, arrivals.permanent(state, projected, card, to) * waited(turns), Double::plus)
            }
        }
        return worth
    }

    /** The cards [effect], as [delayed] will run it, puts onto the battlefield; a null controller is the owner. */
    private fun returns(state: GameState, delayed: DelayedTriggeredAbility, effect: Effect): List<Return> = when (effect) {
        is CompositeEffect -> effect.effects.flatMap { returns(state, delayed, it) }
        is MoveToZoneEffect -> {
            // Face down it comes back as a 2/2 nobody can read, not as this card.
            val id = if (effect.destination == Zone.BATTLEFIELD && effect.faceDown == null) cardOf(state, delayed, effect.target) else null
            when {
                id == null || effect.fromZone?.let { state.logicalZone(id)?.zoneType != it } == true -> emptyList()
                else -> listOf(Return(id, effect.controllerOverride?.let { playerOf(delayed, it) }))
            }
        }
        is MoveCollectionEffect -> {
            val to = effect.destination as? CardDestination.ToZone
            if (to?.zone != Zone.BATTLEFIELD || effect.faceDown != null) emptyList()
            else delayed.carriedCollections[effect.from].orEmpty()
                .filter { it.objectRef?.let(state::isCurrentObject) == true }
                .map { Return(it.entityId, if (!effect.underOwnersControl && to.player == Player.You) delayed.controllerId else null) }
        }
        else -> emptyList()
    }

    /** The object [target] names when [delayed] fires, or null once it is no longer the same one (CR 400.7). */
    private fun cardOf(state: GameState, delayed: DelayedTriggeredAbility, target: EffectTarget): EntityId? {
        val references = delayed.objectReferences.copy(captured = true)
        return when (target) {
            is EffectTarget.SpecificEntity -> target.entityId.takeUnless { references.isBoundLost(it, state) }
            EffectTarget.Self -> delayed.sourceId.takeIf { references.isCurrent(references.source, state) }
            EffectTarget.IterationEntity -> references.iteration?.entityId?.takeIf { references.isIterationCurrent(state) }
            else -> null
        }
    }

    private fun playerOf(delayed: DelayedTriggeredAbility, target: EffectTarget): EntityId? = when (target) {
        EffectTarget.Controller -> delayed.controllerId
        is EffectTarget.SpecificEntity -> target.entityId
        else -> null
    }

    /** How many turns begin before [delayed] fires: 0 later this turn, null when it waits on an event. */
    private fun turnsUntil(state: GameState, delayed: DelayedTriggeredAbility): Int? {
        val scheduled = delayed.fireAtStep ?: return null
        val laterThisTurn = Step.entries.any { it > state.step && delayed.stepScope.matches(scheduled, it) }
        val soonest = maxOf(
            if (laterThisTurn) 0 else 1,
            (delayed.notBeforeTurn ?: state.turnNumber) - state.turnNumber,
        )
        val on = delayed.fireOnPlayerId ?: return soonest
        if (soonest == 0 && state.isActiveTurnFor(on)) return 0
        val shared = state.format.sharesTeamTurns
        var player = state.activePlayerId ?: return soonest
        for (turns in 1..soonest + state.turnOrder.size) {
            player = if (shared) state.getNextTeam(player) else state.getNextPlayer(player)
            if (turns >= soonest && (player == on || shared && on in state.teamOf(player))) return turns
        }
        return null
    }

    companion object {
        /**
         * What being away until later this turn keeps of a permanent's worth: it misses what is left
         * of the turn, and comes back without its counters, its Auras and its readiness to attack.
         */
        const val THIS_TURN = 0.9

        /** What each further player's turn away keeps on top of that: no attack, no block. */
        const val PER_TURN = 0.9

        fun waited(turns: Int): Double = THIS_TURN * PER_TURN.pow(turns)
    }
}
