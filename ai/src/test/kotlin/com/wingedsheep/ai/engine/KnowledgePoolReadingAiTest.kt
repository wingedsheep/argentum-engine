package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.mtg.sets.definitions.mbs.cards.KnowledgePool
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * Knowledge Pool: "each player exiles the top three cards of their library" into a pile that the
 * card's other trigger casts from for free. The imprint fills a pile cast without paying — a banked
 * [IntentTag.FREE_SPELL] — so it is read, not left without an intent.
 */
class KnowledgePoolReadingAiTest : FunSpec({

    test("the imprint of every library top into a pile cast for free reads as a banked free spell") {
        val scripts = listOf(KnowledgePool.script)
        val pileCast = CardIntentAnalyzer.pileCastTags(scripts)
        pileCast shouldContain IntentTag.FREE_SPELL
        val imprint = KnowledgePool.script.triggeredAbilities.first()
        val tags = CardIntentAnalyzer.analyzeEffect(imprint.effect, emptyList(), pileCast = pileCast).tags
        tags shouldContain IntentTag.FREE_SPELL
    }

    test("Knowledge Pool reads fully") {
        val reading = AiReadingAudit.read(KnowledgePool)
        withClue("$reading") { reading.readFully shouldBe true }
    }
})
