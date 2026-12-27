package com.wingedsheep.engine.mechanics.combat

import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.combat.BlockersDeclaredThisCombatComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.sdk.model.EntityId

/**
 * Helpers for the *defending* side of multiplayer combat (CR 802.2).
 *
 * In a Free-for-All game the attacking player declares each creature against a specific
 * player or planeswalker, so a single combat can have several defending players at once.
 * "The defending player" is therefore not a single fixed seat — it is derived per attacking
 * creature from where that creature is attacking (CR 802.2a). These helpers answer "who is
 * defending in this combat" so block declaration can be offered to each of them, in turn
 * order starting from the active player (APNAP, CR 101.4).
 */
object CombatDefenders {

    /** Keep both the defending seat and the original kind of defender if it leaves combat (CR 702.19e). */
    fun attackAt(
        state: GameState,
        defenderId: EntityId,
        bandId: String? = null,
        hadToAttack: Boolean = false,
    ) = AttackingComponent(
        defenderId = defenderId,
        bandId = bandId,
        defendingPlayerId = defendingPlayerOf(state, defenderId),
        hadToAttack = hadToAttack,
        attackedPlaneswalker = defenderId !in state.turnOrder && state.projectedState.isPlaneswalker(defenderId),
    )

    /**
     * The player defending against an attack aimed at [defenderId]: a player defends as
     * themselves, a planeswalker defends on behalf of its controller (CR 508.5), and a **battle
     * defends on behalf of its protector, not its controller** (CR 310.9d — for a battle being
     * attacked, every rule and effect that refers to the defending player means its protector).
     * That asymmetry is the whole point of a Siege: its controller attacks it while an opponent
     * defends it.
     */
    fun defendingPlayerOf(state: GameState, defenderId: EntityId): EntityId {
        if (defenderId in state.turnOrder) return defenderId
        com.wingedsheep.engine.mechanics.battle.Battles.protectorOf(state, defenderId)
            ?.let { return it }
        return state.projectedState.getController(defenderId)
            ?: state.getEntity(defenderId)?.get<ControllerComponent>()?.playerId ?: defenderId
    }

    /** The defending seat persists when an attacked permanent is removed from combat. */
    fun defendingPlayerOf(state: GameState, attack: AttackingComponent, projected: ProjectedState): EntityId? =
        attack.defendingPlayerId ?: if (attack.defenderId in state.turnOrder) attack.defenderId
        else com.wingedsheep.engine.mechanics.battle.Battles.protectorOf(state, attack.defenderId)
            ?: projected.getController(attack.defenderId)

    /** Every distinct defending player in the current combat: anyone who has a creature attacking
     *  them (or their planeswalkers/battles) — and, under shared team turns (Two-Headed Giant), their
     *  whole team (CR 805.10a: every member of the nonactive team is a defending player, so an
     *  un-attacked teammate may still declare blockers to protect the team). Without shared team
     *  turns — Team vs. Team (CR 808) and non-team games — only the directly-attacked players defend
     *  (`sharedTurnTeam` is a singleton there), so a teammate can't block for you. */
    fun defendingPlayers(state: GameState): Set<EntityId> =
        state.getBattlefield()
            .mapNotNull { state.getEntity(it)?.get<AttackingComponent>() }
            .mapNotNull { defendingPlayerOf(state, it, state.projectedState) }
            .flatMap { state.sharedTurnTeam(it) }
            .toSet()

    /** Attackers aimed at this defending side, including its planeswalkers and battles. */
    fun blockableAttackers(state: GameState, playerId: EntityId): List<EntityId> {
        val defendingSide = state.sharedTurnTeam(playerId)
        val projected = state.projectedState
        return state.getBattlefield().filter { id ->
            val attack = state.getEntity(id)?.get<AttackingComponent>() ?: return@filter false
            defendingPlayerOf(state, attack, projected) in defendingSide
        }
    }

    /** Combat's defending seats, including before attack declaration. */
    fun isCombatDefender(state: GameState, playerId: EntityId?): Boolean =
        state.step.phase == com.wingedsheep.sdk.core.Phase.COMBAT &&
            state.activePlayerId?.let { playerId in legalDefendingPlayers(state, it) } == true

    /** True if [playerId] is a defending player in the current combat. */
    fun isDefendingPlayer(state: GameState, playerId: EntityId): Boolean =
        defendingPlayers(state).contains(playerId)

    /**
     * The opponents [attackingPlayer]'s creatures are allowed to attack under the game's
     * [com.wingedsheep.sdk.core.AttackMode] (CR 802 / 803). This is the single source of truth
     * for the attack-mode seat restriction: the legal-action enumerator filters its
     * `validAttackTargets` hint by it, and `AttackModeDefenderRule` enforces it at declaration.
     *
     * - [AttackMode.MULTIPLE] — every opponent still in the game (CR 802.2).
     * - [AttackMode.LEFT] — only the opponent in the next remaining seat (CR 803.1a). Turn order
     *   proceeds to the left (CR 101.4), so "the player to your left" is [GameState.getNextPlayer].
     * - [AttackMode.RIGHT] — only the opponent in the previous remaining seat (CR 803.1b), via
     *   [GameState.getPreviousPlayer].
     *
     * A planeswalker/battle is attackable iff its controller/protector is in this set (the caller
     * maps it). Departed players are already skipped by the seat helpers, so in Free-for-All the
     * left/right neighbour is always an opponent exactly one seat away. In a team game it can be a
     * teammate: then the nearest opponent on that side is more than one seat away and the player
     * can't attack at all (CR 803.1a / 803.1b).
     */
    fun legalDefendingPlayers(state: GameState, attackingPlayer: EntityId): Set<EntityId> =
        when (state.attackMode) {
            com.wingedsheep.sdk.core.AttackMode.MULTIPLE -> state.getOpponents(attackingPlayer).toSet()
            com.wingedsheep.sdk.core.AttackMode.LEFT ->
                adjacentOpponent(state, attackingPlayer,
                    if (state.turnOrderReversed) state.getPreviousPlayer(attackingPlayer) else state.getNextPlayer(attackingPlayer))
            com.wingedsheep.sdk.core.AttackMode.RIGHT ->
                adjacentOpponent(state, attackingPlayer,
                    if (state.turnOrderReversed) state.getNextPlayer(attackingPlayer) else state.getPreviousPlayer(attackingPlayer))
        }

    private fun adjacentOpponent(state: GameState, attackingPlayer: EntityId, neighbour: EntityId): Set<EntityId> =
        if (neighbour in state.getOpponents(attackingPlayer)) setOf(neighbour) else emptySet()

    /**
     * Everything [attackingPlayer] may declare an attack on this combat, before any per-creature
     * rule narrows it: the [legalDefendingPlayers], then the planeswalkers they control and the
     * battles they protect (CR 310.9b — which is why a Siege the attacking player controls
     * themselves appears once an opponent protects it).
     */
    fun attackTargets(state: GameState, projected: ProjectedState, attackingPlayer: EntityId): List<EntityId> {
        val opponents = legalDefendingPlayers(state, attackingPlayer)
        return opponents.toList() + state.getBattlefield().filter { entityId ->
            when {
                projected.isBattle(entityId) ->
                    com.wingedsheep.engine.mechanics.battle.Battles.canBeAttackedBy(state, entityId, attackingPlayer, opponents)
                projected.isPlaneswalker(entityId) -> projected.getController(entityId) in opponents
                else -> false
            }
        }
    }

    /**
     * True if a creature [controllerId] puts onto the battlefield attacking may attack
     * [defenderId] (CR 508.4 / 506.3c): a defending player still in the game, a planeswalker on the
     * battlefield controlled by a defending player, or a battle on the battlefield protected by a
     * defending player that [controllerId] may attack (CR 310.9b). The one legality check every
     * "enters attacking" path shares — a carried defender (Sneak) is re-validated with it, and a
     * chosen one ([enteringAttackTargets]) is drawn from it.
     */
    fun isLegalEnteringAttackTarget(state: GameState, controllerId: EntityId, defenderId: EntityId): Boolean {
        val defending = legalDefendingPlayers(state, controllerId)
        if (defenderId in state.turnOrder) return defenderId in defending
        if (defenderId !in state.getBattlefield()) return false
        val projected = state.projectedState
        return (projected.isPlaneswalker(defenderId) && projected.getController(defenderId) in defending) ||
            (projected.isBattle(defenderId) &&
                com.wingedsheep.engine.mechanics.battle.Battles.canBeAttackedBy(state, defenderId, controllerId, defending))
    }

    /**
     * Whether a creature put onto the battlefield attacking under [playerId]'s control can be
     * attacking at all: only an attacking player — the active player, or under shared team turns
     * any player on the active team — controls attackers. A token created "tapped and attacking"
     * under anyone else (Crafty Cutpurse taking an attacker's token) enters tapped, not attacking.
     * True when no turn is running (bare test states), which keeps the old default.
     */
    fun isAttackingPlayer(state: GameState, playerId: EntityId): Boolean {
        val active = state.activePlayerId ?: return true
        return playerId in state.sharedTurnTeam(active)
    }

    /**
     * Everything a creature [controllerId] puts onto the battlefield attacking could be attacking
     * (CR 508.4) — the defending players, then their planeswalkers, then the battles they protect.
     * Empty outside the combat phase or when [controllerId] isn't an attacking player — the active
     * player, or under shared team turns any player on the active team (CR 805.10a): such a
     * creature enters but is never attacking (CR 506.3b).
     */
    fun enteringAttackTargets(state: GameState, controllerId: EntityId): List<EntityId> {
        val active = state.activePlayerId
        if (state.step.phase != com.wingedsheep.sdk.core.Phase.COMBAT || active == null ||
            controllerId !in state.sharedTurnTeam(active)
        ) {
            return emptyList()
        }
        val defending = legalDefendingPlayers(state, controllerId)
        val projected = state.projectedState
        val permanents = state.getBattlefield()
            .filter { isLegalEnteringAttackTarget(state, controllerId, it) }
        return state.turnOrder.filter { it in defending } +
            permanents.filter { projected.isPlaneswalker(it) } +
            permanents.filterNot { projected.isPlaneswalker(it) }
    }

    /**
     * All defending seats during combat, including before attackers are declared and seats
     * with no attackers assigned. All opponents defend even when attack-left/right limits
     * attack targets; shared team turns include every player on the defending team. Outside combat nobody
     * defends. Unlike [defendingPlayersInApnapOrder], this does not inspect attack assignments.
     */
    fun allDefendingPlayersInApnapOrder(state: GameState): List<EntityId> {
        if (state.step.phase != com.wingedsheep.sdk.core.Phase.COMBAT) return emptyList()
        val active = state.activePlayerId ?: return emptyList()
        val defenders = state.getOpponents(active)
            .flatMap { state.sharedTurnTeam(it) }.toSet()
        return state.apnapOrder.filter { it in defenders }
    }

    /**
     * Every player **being attacked** right now, in APNAP order: each player some attacking
     * creature on the battlefield is attacking directly. A player whose planeswalker or battle is
     * the only thing attacked isn't "being attacked" (CR 802.4 tells the two apart), and neither is
     * a defending player no creature attacks. Read live, so a player stops being attacked once the
     * last creature attacking them leaves combat. Backs [com.wingedsheep.sdk.scripting.references.Player.EachAttackedPlayer].
     */
    fun attackedPlayersInApnapOrder(state: GameState): List<EntityId> {
        if (state.step.phase != com.wingedsheep.sdk.core.Phase.COMBAT) return emptyList()
        val attacked = state.getBattlefield()
            .mapNotNull { state.getEntity(it)?.get<AttackingComponent>()?.defenderId }
            .filter { it in state.turnOrder }
            .toSet()
        if (attacked.isEmpty()) return emptyList()
        return state.apnapOrder.filter { it in attacked }
    }

    /**
     * The defending players ordered for sequential block declaration: turn order starting
     * from the active player (CR 101.4 APNAP). The active player is never a defender, so in
     * practice this is the defenders in turn order after the active player, wrapping around.
     */
    fun defendingPlayersInApnapOrder(state: GameState): List<EntityId> {
        val defenders = defendingPlayers(state)
        if (defenders.isEmpty()) return emptyList()
        val order = state.turnOrder
        if (order.isEmpty()) return defenders.toList()
        val startIdx = state.activePlayerId?.let { order.indexOf(it) }?.coerceAtLeast(0) ?: 0
        return (order.indices)
            .map { order[(startIdx + it) % order.size] }
            .filter { it in defenders }
    }

    /**
     * Who is next once a defending player's blocks are in. With more than one defending player,
     * each declares in APNAP order and nobody receives priority until every declaration is made
     * (CR 802.4), so the baton goes straight to the next defender who still owes one — not on a lap
     * of the table, where a seat that isn't being attacked would get a window mid-declaration. Once
     * every defender has declared, the active player gets priority (CR 509.2).
     *
     * Every path that finishes a block declaration ends here: the plain one, one that paused for a
     * block tax, and one made by splitting blockers into piles.
     */
    fun handOnAfterBlockDeclaration(state: GameState): GameState {
        val next = defendingPlayersInApnapOrder(state).firstOrNull { defender ->
            state.getEntity(defender)?.has<BlockersDeclaredThisCombatComponent>() != true
        }
        return state.withPriority(next ?: state.activePlayerId)
    }
}
