package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.mtg.sets.definitions.m11.cards.ConundrumSphinx
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain

/**
 * "Each player reveals the top card of their library. If the card a player revealed has the name
 * they chose, that player puts it into their hand" (Conundrum Sphinx): a per-player loop collecting
 * each library top, then a for-each moving the matches into hand — a dig that can hand us a card,
 * not the bounce an unplaced move to hand reads as on the battlefield.
 */
class RevealedNameDigReadingAiTest : FunSpec({
    test("a revealed card put into its owner's hand reads as card draw, not removal") {
        val tags = CardIntentAnalyzer.analyze(ConundrumSphinx).tags
        tags shouldContain IntentTag.DRAW
        tags shouldNotContain IntentTag.REMOVAL
    }
})
