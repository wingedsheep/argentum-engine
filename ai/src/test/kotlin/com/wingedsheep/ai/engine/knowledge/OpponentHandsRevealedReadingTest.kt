package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.mtg.sets.definitions.leg.cards.Revelation
import com.wingedsheep.mtg.sets.definitions.usg.cards.Telepathy
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain

/**
 * "Your opponents play with their hands revealed" (Telepathy, Seer's Vision) shows us their hands
 * any time — [IntentTag.HIDDEN_INFO], like Keeper of the Lens. The every-player form (Revelation)
 * shows our hand as much as theirs and earns no tag.
 */
class OpponentHandsRevealedReadingTest : FunSpec({

    test("opponents playing with their hands revealed reads as hidden information") {
        CardIntentAnalyzer.analyze(Telepathy).tags shouldContain IntentTag.HIDDEN_INFO
        CardIntentAnalyzer.analyze(Revelation).tags shouldNotContain IntentTag.HIDDEN_INFO
    }
})
