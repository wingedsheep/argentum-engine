package com.wingedsheep.engine.mechanics.optout

import com.wingedsheep.engine.handlers.effects.library.LibrarySearchRestrictions
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.model.EntityId

/**
 * The one seam behind the CR 116.2d special action ("Some effects from static abilities allow a
 * player to take an action to ignore the effect from that ability for a duration"): which
 * permanents' static effects a player may pay to ignore, and at what price.
 *
 * `IgnoreStaticEffectEnumerator` offers and `IgnoreStaticEffectHandler` takes the action through
 * [ignoreCost] alone; the payment itself is source-generic
 * ([com.wingedsheep.engine.state.components.player.IgnoresStaticEffectsComponent]). Today one
 * static carries an opt-out — `PlayersCantSearchLibraries.ignoreCost` (Leonin Arbiter), honoured
 * by [LibrarySearchRestrictions]. A new opt-out static adds its lookup here and its own
 * consumer's check of [LibrarySearchRestrictions.hasIgnored]-style payment.
 */
object StaticEffectOptOuts {

    /**
     * The cost [playerId] may pay now to ignore [sourceId]'s static effect until end of turn, or
     * null when [sourceId] has no such effect binding them or they've already paid for it this turn.
     */
    fun ignoreCost(state: GameState, playerId: EntityId, sourceId: EntityId): ManaCost? =
        LibrarySearchRestrictions.ignoreCost(state, playerId, sourceId)
}
