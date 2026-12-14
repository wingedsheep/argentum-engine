package com.wingedsheep.engine.legalactions.utils

import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.PlayFromHandOf

/**
 * The [PlayFromHandOf] permissions — "you may play lands and cast spells from that player's hand
 * this turn" (Sen Triplets) — resolved for one player: which *other* players' hands they may play
 * from right now.
 *
 * The permission is granted durationally into [GameState.grantedStaticAbilities], anchored to the
 * player who holds it (or to a permanent they control), with `handOwner` pinned to a concrete
 * player as the grant resolves — the hand sibling of [LibraryTopGrants], whose holder and owner
 * reading it shares. The one place the cast and land-play enumerators and handlers ask, so what a
 * player is offered and what they may play never disagree.
 */
object HandPlayGrants {

    /** The players other than [playerId] whose hand [playerId] may play from, in turn order. */
    fun openHandOwners(state: GameState, playerId: EntityId): List<EntityId> {
        val grants = state.projectedState.liveStaticGrants
        if (grants.isEmpty()) return emptyList()
        var owners: MutableSet<EntityId>? = null
        for (grant in grants) {
            val ability = grant.ability as? PlayFromHandOf ?: continue
            if (LibraryTopGrants.holderOf(state, grant) != playerId) continue
            val owner = LibraryTopGrants.libraryOwnerId(ability.handOwner, playerId) ?: continue
            if (owner == playerId || owner !in state.turnOrder) continue
            (owners ?: mutableSetOf<EntityId>().also { owners = it }).add(owner)
        }
        val found = owners ?: return emptyList()
        return state.turnOrder.filter { it in found }
    }

    /** Every card in a hand [playerId] may play from other than their own. */
    fun cardsInOpenHands(state: GameState, playerId: EntityId): List<EntityId> =
        openHandOwners(state, playerId).flatMap { state.getHand(it) }

    /** Whether [cardId] sits in another player's hand that [playerId] may play from. */
    fun isInOpenHand(state: GameState, playerId: EntityId, cardId: EntityId): Boolean =
        openHandOwners(state, playerId).any { cardId in state.getHand(it) }
}
