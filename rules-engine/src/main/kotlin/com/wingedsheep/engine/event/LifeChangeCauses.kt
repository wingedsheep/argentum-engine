package com.wingedsheep.engine.event

import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.LifeChangeCause

/**
 * Whether this cause covers a change to [playerId]'s life total made by a spell or ability
 * [causeControllerId] controls — null when no spell or ability made it (combat damage, a cost).
 */
internal fun LifeChangeCause.admits(playerId: EntityId, causeControllerId: EntityId?): Boolean = when (this) {
    LifeChangeCause.Any -> true
    LifeChangeCause.OwnSpellOrAbility -> causeControllerId == playerId
}
