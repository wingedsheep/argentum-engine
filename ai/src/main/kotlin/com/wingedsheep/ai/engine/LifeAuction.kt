package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.core.OpenLifeBidContinuation
import com.wingedsheep.engine.core.PendingDecision
import com.wingedsheep.engine.core.Suspension
import com.wingedsheep.engine.state.GameState

/**
 * Keeps the AI's bids in an open life auction (Illicit Auction, Mages' Contest) survivable. A bid
 * may legally exceed the bidder's life total, so nothing in the decision itself stops a bidding war
 * or a lethal bid.
 */
internal object LifeAuction {

    private fun auctionFor(state: GameState, decision: PendingDecision): OpenLifeBidContinuation? =
        (state.peekContinuation() as? Suspension)?.takeIf { it.question.id == decision.id }
            ?.answer as? OpenLifeBidContinuation

    /** [decision] is an offer to top a bid that can't be topped without dying. */
    fun mustPass(state: GameState, decision: PendingDecision): Boolean {
        val auction = auctionFor(state, decision) ?: return false
        return auction.highBid + 1 >= state.lifeTotal(decision.playerId)
    }

    /** [decision] narrowed to the bids its player survives, or unchanged when it isn't a bid. */
    fun survivableBids(state: GameState, decision: ChooseNumberDecision): ChooseNumberDecision {
        if (auctionFor(state, decision) == null) return decision
        val highest = (state.lifeTotal(decision.playerId) - 1).coerceIn(decision.minValue, decision.maxValue)
        return decision.copy(maxValue = highest)
    }
}
