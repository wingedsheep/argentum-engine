package com.wingedsheep.engine.mechanics.battle

import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.DefeatTriggerArmedComponent
import com.wingedsheep.engine.state.components.battlefield.ProtectorComponent
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.model.EntityId

/**
 * The battle card type (CR 310) in one place: its defense, its protector, and who may attack it.
 *
 * A battle is a permanent that is *attacked* rather than one that attacks. Three facts define it
 * and every consumer in the engine reads them through this object rather than re-deriving them:
 *
 *  - **Defense is counters.** A battle's defense is its number of defense counters (CR 310.4c); it
 *    enters with its printed defense number of them (CR 310.4b) and damage removes that many
 *    (CR 120.3h). [defenseOf].
 *  - **A protector, not a controller, defends it.** Every battle has a player designated as its
 *    protector (CR 310.9), and for a battle being attacked *that* player — not its controller — is
 *    the defending player for every rule and effect (CR 310.9d). [protectorOf].
 *  - **Its protector can never attack it.** Anyone for whom the protector is a defending player
 *    can, which for a Siege notably includes the battle's own controller (CR 310.9b).
 *    [canBeAttackedBy].
 */
object Battles {

    /**
     * The counter kind a battle's defense is made of. Used by the intrinsic entry ability
     * (CR 310.4b), by damage (CR 120.3h), and by the defeat trigger (CR 310.12b).
     */
    val DEFENSE_COUNTER: CounterType = CounterType.DEFENSE

    /** True if [entityId] is a battle on the battlefield, per projected types (CR 310). */
    fun isBattle(state: GameState, entityId: EntityId): Boolean =
        state.projectedState.isBattle(entityId)

    /**
     * True if [entityId] is a Siege — the only battle type printed so far, and the one whose
     * protector must be an opponent of its controller (CR 310.12a). Note that CR 310.12 says only
     * that *some* battles have the subtype (it said "all currently existing battles" until the
     * August 7, 2026 update), so this is a real test and not a formality: 704.5v's defeat-trigger
     * reprieve and [eligibleProtectors] both branch on it. Read from projected
     * subtypes so a type-changing effect is respected.
     */
    fun isSiege(state: GameState, entityId: EntityId): Boolean =
        isBattle(state, entityId) && state.projectedState.hasSubtype(entityId, Subtype.SIEGE.value)

    /** A battle's defense: its number of defense counters (CR 310.4c). 0 when it has none. */
    fun defenseOf(state: GameState, entityId: EntityId): Int =
        state.getEntity(entityId)?.get<CountersComponent>()?.getCount(CounterType.DEFENSE) ?: 0

    /**
     * The player designated as [entityId]'s protector (CR 310.9), or null if none is designated
     * yet — a gap [com.wingedsheep.engine.mechanics.sba.permanent.BattleProtectorCheck] closes as a
     * state-based action (CR 704.5x).
     */
    fun protectorOf(state: GameState, entityId: EntityId): EntityId? =
        state.getEntity(entityId)?.get<ProtectorComponent>()?.playerId

    /**
     * The players who may legally be [battleId]'s protector, in turn order (CR 310.9a). Determined
     * by the battle's type: a Siege's protector must be an opponent of its controller (CR 310.12a);
     * for a battle with no battle types **only its controller can be its protector** (CR 310.9a,
     * which said "its controller becomes its protector" until the August 7, 2026 update restated it
     * as an eligibility rule — the same set, said the way this function answers).
     *
     * Empty means no player qualifies, which puts the battle into its owner's graveyard
     * (CR 704.5x / 704.5y).
     */
    fun eligibleProtectors(state: GameState, battleId: EntityId): List<EntityId> {
        val controller = state.projectedState.getController(battleId) ?: return emptyList()
        // Only players still in the game qualify: `turnOrder` keeps players who have lost, and a
        // departed protector must be replaced (CR 704.5y), not re-offered. "Opponent" is the team-
        // aware one (CR 102.3), so a Two-Headed Giant teammate can't protect your Siege.
        return if (isSiege(state, battleId)) {
            state.getOpponents(controller)
        } else {
            listOf(controller).filter { it in state.activePlayers }
        }
    }

    /**
     * Clears every [DefeatTriggerArmedComponent]. Called by the Settler once it has detected the
     * triggers an action caused: a Siege defeated in combat is then spared by its queued defeat
     * trigger (CR 704.5v), so the marker that bridged the gap before detection is no longer needed.
     */
    fun disarmDefeatTriggers(state: GameState): GameState {
        if (!state.anyEntityHas<DefeatTriggerArmedComponent>()) return state
        var newState = state
        for (entityId in state.getBattlefield()) {
            if (state.getEntity(entityId)?.has<DefeatTriggerArmedComponent>() == true) {
                newState = newState.updateEntity(entityId) { it.without<DefeatTriggerArmedComponent>() }
            }
        }
        return newState
    }

    /**
     * True if [attackerPlayerId]'s creatures may attack [battleId] (CR 310.9b): a battle can be
     * attacked by any attacking player for whom its protector is a defending player, and never by
     * its protector. The battle's *controller* is irrelevant — which is exactly why a player can
     * attack a Siege they control once an opponent is protecting it.
     */
    fun canBeAttackedBy(
        state: GameState,
        battleId: EntityId,
        attackerPlayerId: EntityId,
        legalDefendingPlayers: Set<EntityId>
    ): Boolean {
        val protector = protectorOf(state, battleId) ?: return false
        if (protector == attackerPlayerId) return false
        return protector in legalDefendingPlayers
    }
}
