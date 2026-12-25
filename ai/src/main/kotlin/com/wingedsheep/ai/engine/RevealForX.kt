package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.ActivateAbilityRevealContinuation
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.Suspension
import com.wingedsheep.engine.state.GameState

/**
 * Recognises the pick behind an `AbilityCost.RevealX` cost — "Reveal X white cards from your hand"
 * (Martyr of Sands), where the number revealed is X. The cards never leave the hand, so unlike every
 * other cost selection the answer is all of them, not as few as allowed.
 */
internal object RevealForX {
    fun isAsked(state: GameState, decision: SelectCardsDecision): Boolean {
        val answer = (state.peekContinuation() as? Suspension)?.takeIf { it.question.id == decision.id }?.answer
        return answer is ActivateAbilityRevealContinuation && answer.count == null
    }
}
