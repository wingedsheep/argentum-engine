package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.mtg.sets.definitions.m10.cards.SphinxAmbassador
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * "Search that player's library for a card … you may put it onto the battlefield under your
 * control" (Sphinx Ambassador): a card out of another player's library onto our battlefield is a
 * permanent we never paid for — [IntentTag.FREE_SPELL], as a creature put in from our own hand
 * is. It is no tutor: the library searched is not ours.
 */
class ForeignLibraryToBattlefieldReadingTest : FunSpec({

    test("another player's library card put onto our battlefield reads as a free permanent") {
        val tags = CardIntentAnalyzer.analyze(SphinxAmbassador).tags
        tags shouldContain IntentTag.FREE_SPELL
        tags shouldNotContain IntentTag.TUTOR
        AiReadingAudit.read(SphinxAmbassador).readFully shouldBe true
    }
})
