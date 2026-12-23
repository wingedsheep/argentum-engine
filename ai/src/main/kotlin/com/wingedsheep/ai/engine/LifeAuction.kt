package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.OpenLifeBidContinuation
import com.wingedsheep.engine.core.PendingDecision
import com.wingedsheep.engine.core.Suspension
import com.wingedsheep.engine.state.GameState

/**
 * Keeps the AI out of an open life auction (Illicit Auction, Mages' Contest) it can't survive
 * winning. Once it does bid, the decision's practical range already stops below its life total.
 */
internal object LifeAuction {

    /** [decision] is an offer to top a bid that can't be topped without dying. */
    fun mustPass(state: GameState, decision: PendingDecision): Boolean {
        val auction = (state.peekContinuation() as? Suspension)?.takeIf { it.question.id == decision.id }
            ?.answer as? OpenLifeBidContinuation ?: return false
        return auction.highBid + 1 >= state.lifeTotal(decision.playerId)
    }
}
