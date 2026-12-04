package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.mtg.sets.definitions.som.cards.CerebralEruption
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * "Target opponent reveals the top card of their library … If a land card is revealed this way,
 * return Cerebral Eruption to its owner's hand": the only card moved to a hand is the spell itself,
 * a rebuy — nothing is selected out of the library into hand.
 */
class ReturnSelfToHandIntentAiTest : FunSpec({

    test("a spell returning itself beside a library-top reveal doesn't select a card into hand") {
        CardIntentAnalyzer.analyze(CerebralEruption).selectsIntoHand shouldBe false
    }
})
