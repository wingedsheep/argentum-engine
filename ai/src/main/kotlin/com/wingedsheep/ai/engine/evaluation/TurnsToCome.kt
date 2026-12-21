package com.wingedsheep.ai.engine.evaluation

import com.wingedsheep.ai.engine.OpponentAggregate
import com.wingedsheep.ai.engine.lifePoolsOf
import com.wingedsheep.ai.engine.sidesFor
import com.wingedsheep.engine.core.ExtraTurnSkips
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.player.ExtraTurnsComponent
import com.wingedsheep.engine.state.components.player.PendingExtraTurn
import com.wingedsheep.engine.state.components.player.PlayerTurnHijackedComponent
import com.wingedsheep.engine.state.components.player.SkipNextTurnComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.HijackScope

/**
 * Turns a player has **coming that the turn order doesn't show** — extra turns waiting to begin, and
 * real turn skips — [com.wingedsheep.ai.engine.AiProfile.extraTurnsAreTurns].
 *
 * "Target player takes an extra turn after this one" (Time Warp, Walk the Aeons) changes nothing on
 * the board: it puts a [PendingExtraTurn] on the taker's [ExtraTurnsComponent] and a scheduling
 * bypass on everyone else. With no term for either, the spell read as a card and five mana thrown
 * away, so the AI held it with the mana up. "You skip your next turn" (Meditate) read the other way:
 * the cards drawn, and the turn they cost free.
 *
 * Each coming turn is priced, in life units, as what one of the taker's turns does:
 *  - a draw and a fresh land drop and untap ([DRAW], [UNTAP_AND_LAND]) — no untap on a turn whose
 *    untap step is skipped (Savor the Moment);
 *  - a swing: about [CONNECTS] of the taker's side's settled power reaches the opposing side, priced
 *    at [LifeDifferential.lifeValue]'s own rate, so the turn that puts them in burn range is worth
 *    more than one at 20 life and a lethal one is worth the game. Every creature counts — the extra
 *    turn untaps it and no one is summoning sick by then — except a defender or a creature that
 *    can't attack, and, when the untap step is skipped, a tapped one.
 *
 * A real skip ([SkipNextTurnComponent.turns] less its [SkipNextTurnComponent.extraTurnBypasses]) is
 * the same turn taken away. An extra turn with a "lose the game at the beginning of that turn's end
 * step" rider (Final Fortune) is the game either way: won when the side's power still covers their
 * life after each untapped blocker stops its biggest attacker, and lost otherwise. An extra turn a
 * standing replacement would skip (Ugin's Nexus, Trouble in Pairs) is worth nothing.
 * A player whose next turn is hijacked (Emrakul, the Promised End) gets
 * one extra turn back for the one taken: that one is not a turn more.
 *
 * Bypasses are not skips — they are how another player's extra turn is scheduled, and the turn they
 * delay is not lost. Both sides are priced: their extra turn is ours to fear.
 */
object TurnsToCome : BoardFeature {

    /** A turn's draw, in life units: about what a card in hand is worth to [CardAdvantage]. */
    const val DRAW = 1.5

    /** A turn's untap and land drop: another round of mana to spend, in life units. */
    const val UNTAP_AND_LAND = 1.0

    /**
     * The share of a side's power that connects on a turn of its own. Blockers, removal and tricks
     * take the rest; half keeps an unblocked swing from being priced as certain while still making
     * the extra turn with a lethal board the best play there is.
     */
    const val CONNECTS = 0.5

    override fun score(state: GameState, projected: ProjectedState, playerId: EntityId): Double {
        if (state.turnOrder.none { hasTurnsToCome(state, it) }) return 0.0
        val sides = state.sidesFor(playerId) ?: return 0.0
        return sides.against(OpponentAggregate.THREAT) { opponent ->
            sideValue(state, projected, sides.mine, opponent) - sideValue(state, projected, opponent, sides.mine)
        }
    }

    private fun hasTurnsToCome(state: GameState, player: EntityId): Boolean {
        val entity = state.getEntity(player) ?: return false
        return entity.get<ExtraTurnsComponent>()?.pending?.isNotEmpty() == true ||
            entity.get<SkipNextTurnComponent>()?.let { it.turns > it.extraTurnBypasses } == true
    }

    /** What [side]'s coming and skipped turns are worth to it, facing [against]. */
    private fun sideValue(state: GameState, projected: ProjectedState, side: List<EntityId>, against: List<EntityId>): Double {
        val extra = side.flatMap { extraTurns(state, it) }
        val skipped = side.sumOf { player ->
            state.getEntity(player)?.get<SkipNextTurnComponent>()?.let { (it.turns - it.extraTurnBypasses).coerceAtLeast(0) } ?: 0
        }
        if (extra.isEmpty() && skipped == 0) return 0.0
        val theirLife = state.lifePoolsOf(against).minOrNull() ?: return 0.0
        val attackers = attackerPowers(state, projected, side, untappedOnly = false)
        val untappedAttackers by lazy(LazyThreadSafetyMode.NONE) { attackerPowers(state, projected, side, untappedOnly = true) }

        fun swing(swingPower: Int, turns: Int = 1): Double =
            LifeDifferential.lifeValue(theirLife) - LifeDifferential.lifeValue(theirLife - (swingPower * CONNECTS * turns).toInt())

        val gained = extra.sumOf { turn ->
            val swingers = if (turn.skipUntapStep) untappedAttackers else attackers
            when {
                !turn.loseAtEndStep ->
                    DRAW + (if (turn.skipUntapStep) 0.0 else UNTAP_AND_LAND) + swing(swingers.sum())
                swingers.drop(blockerCount(state, projected, against)).sum() >= theirLife ->
                    LifeDifferential.lifeValue(theirLife) - LifeDifferential.lifeValue(0)
                else ->
                    LifeDifferential.lifeValue(0) - LifeDifferential.lifeValue(state.lifePoolsOf(side).minOrNull() ?: 0)
            }
        }
        val lost = if (skipped == 0) 0.0 else skipped * (DRAW + UNTAP_AND_LAND) + swing(attackers.sum(), skipped)
        return gained - lost
    }

    /**
     * [player]'s pending extra turns, less the one handed back for a hijacked next turn; none when a
     * standing replacement would skip them.
     */
    private fun extraTurns(state: GameState, player: EntityId): List<PendingExtraTurn> {
        val entity = state.getEntity(player) ?: return emptyList()
        val pending = entity.get<ExtraTurnsComponent>()?.pending.orEmpty()
        if (pending.isEmpty() || ExtraTurnSkips.skipping(state, listOf(player)) != null) return emptyList()
        val hijack = entity.get<PlayerTurnHijackedComponent>()
        val handedBack = hijack != null && hijack.scope == HijackScope.NextTurn &&
            hijack.controllerId != player
        return if (handedBack) pending.drop(1) else pending
    }

    /** The settled power of each creature [side] could swing with, biggest first. */
    private fun attackerPowers(state: GameState, projected: ProjectedState, side: List<EntityId>, untappedOnly: Boolean): List<Int> =
        side.flatMap { projected.getBattlefieldControlledBy(it) }
            .filter { id ->
                projected.isCreature(id) && !projected.cantAttack(id) && !projected.hasKeyword(id, Keyword.DEFENDER) &&
                    !(untappedOnly && isTapped(state, id))
            }
            .map { ExpiringStats.settledPower(state, projected, it).coerceAtLeast(0) }
            .sortedDescending()

    /** Creatures [side] could block with as the board stands: it does not untap before the turn. */
    private fun blockerCount(state: GameState, projected: ProjectedState, side: List<EntityId>): Int =
        side.sumOf { player ->
            projected.getBattlefieldControlledBy(player).count { id ->
                projected.isCreature(id) && !projected.cantBlock(id) && !isTapped(state, id)
            }
        }

    private fun isTapped(state: GameState, id: EntityId): Boolean = state.getEntity(id)?.has<TappedComponent>() == true
}
