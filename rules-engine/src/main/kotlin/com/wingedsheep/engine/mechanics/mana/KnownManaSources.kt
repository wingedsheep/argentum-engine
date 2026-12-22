package com.wingedsheep.engine.mechanics.mana

import com.wingedsheep.sdk.model.EntityId

/**
 * One answer of [ManaSolver.findAvailableManaSources], kept on the state it was found in, with the
 * [earlier] ones behind it. Offering, validating and paying for a spell each ask for the same
 * player's sources in the same state, and finding them reads every permanent that player controls.
 *
 * Writes may race: losing one costs a second search, not a wrong answer.
 */
internal class KnownManaSources(
    private val solver: ManaSolver,
    private val playerId: EntityId,
    /** The payment asked about, which only matters when [dependsOnPayment]. */
    private val payment: SpellPaymentContext?,
    private val dependsOnPayment: Boolean,
    private val sources: List<ManaSource>,
    private val earlier: KnownManaSources?,
) {
    fun find(solver: ManaSolver, playerId: EntityId, payment: SpellPaymentContext?): List<ManaSource>? {
        var known: KnownManaSources? = this
        while (known != null) {
            if (known.solver === solver && known.playerId == playerId &&
                (!known.dependsOnPayment || known.payment == payment)
            ) return known.sources
            known = known.earlier
        }
        return null
    }
}
