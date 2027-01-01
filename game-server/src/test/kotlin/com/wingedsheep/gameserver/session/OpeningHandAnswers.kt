package com.wingedsheep.gameserver.session

import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.SubmitDecision

/**
 * Answer the opening-hand question (CR 103.6) every player is asked once all hands are kept, for
 * those with no card to use, as their browsers would. The first turn begins after the last of them.
 */
fun GameSession.passEmptyOpeningHands() {
    while (true) {
        val question = getStateForTesting()?.pendingDecision as? SelectCardsDecision ?: return
        if (question.prompt != "Use a card from your opening hand?") return
        val answer = SubmitDecision(question.playerId, CardsSelectedResponse(question.id, emptyList()))
        val result = executeAction(question.playerId, answer)
        check(result !is GameSession.ActionResult.Failure) { "Empty opening hand refused: $result" }
    }
}
