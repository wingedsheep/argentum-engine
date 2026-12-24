package com.wingedsheep.engine.support

import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.player.ExtraTurnsComponent
import com.wingedsheep.sdk.model.EntityId

/** How many extra turns [player] has been given that haven't begun yet. */
fun GameState.pendingExtraTurns(player: EntityId): Int =
    getEntity(player)?.get<ExtraTurnsComponent>()?.pending?.size ?: 0
