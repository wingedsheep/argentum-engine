package com.wingedsheep.engine.handlers.effects.permanent.control

import com.wingedsheep.engine.mechanics.combat.CombatRemovalHelper
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.RingBearerComponent
import com.wingedsheep.sdk.model.EntityId

/**
 * What a permanent loses when another player takes control of it.
 *
 * - It is removed from combat (CR 506.4), at once and whoever the new controller is: a teammate
 *   taking an attacker leaves it on the attacking team, so no later look at the board could tell.
 * - It stops being a Ring-bearer (CR 701.54a: "until another creature becomes your Ring-bearer or
 *   another player gains control of it"). The designation ends for good: a Threaten that wears off
 *   doesn't bring it back.
 *
 * Call this wherever control of a permanent actually moves, after the change is in [state].
 */
internal fun afterControlChange(
    state: GameState,
    permanentId: EntityId,
    newControllerId: EntityId
): GameState {
    val outOfCombat = CombatRemovalHelper.removeFromCombat(state, permanentId)
    val bearer = outOfCombat.getEntity(permanentId)?.get<RingBearerComponent>() ?: return outOfCombat
    if (bearer.ownerId == newControllerId) return outOfCombat
    return outOfCombat.updateEntity(permanentId) { it.without<RingBearerComponent>() }
}
