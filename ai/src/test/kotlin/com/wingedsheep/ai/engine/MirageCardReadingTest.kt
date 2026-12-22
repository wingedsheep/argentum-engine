package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

class MirageCardReadingTest : ScenarioTestBase() {
    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    init {
        test("land untapping is helpful, and an opponent counted only for damage is neutral") {
            intents.spellTargetPolarities("Early Harvest") shouldBe listOf(TargetPolarity.BENEFICIAL)
            intents.spellTargetPolarities("Superior Numbers") shouldBe
                listOf(TargetPolarity.HARMFUL, TargetPolarity.FLEXIBLE)
        }

        test("redirection is not countering and a life auction can take opposing creatures") {
            CardIntentAnalyzer.analyze(cardRegistry.getCard("Meddle")!!).tags shouldContain IntentTag.SPELL_REDIRECT
            intents.spellTargetPolarities("Illicit Auction") shouldBe listOf(TargetPolarity.HARMFUL)
        }

        test("linked exile supports recursion and draw selection") {
            CardIntentAnalyzer.analyze(cardRegistry.getCard("Purgatory")!!).tags shouldContain IntentTag.RECURSION
            CardIntentAnalyzer.analyze(cardRegistry.getCard("Mangara's Tome")!!).tags shouldContain IntentTag.CARD_SELECTION
        }

        test("an opponent deciding whether to replace damage is a legal target") {
            AiReadingAudit.audit(cardRegistry.getCard("Soul Echo")!!) shouldBe emptyList<AiReadingAudit.Flag>()
        }

        test("mandatory phasing, self-imposed drawbacks and token cleanup need no offensive intent") {
            for (name in listOf("Taniwha", "Lead Golem", "Mist Dragon", "Tombstone Stairwell")) {
                AiReadingAudit.audit(cardRegistry.getCard(name)!!) shouldBe emptyList<AiReadingAudit.Flag>()
            }
        }

        test("making an unblocked creature blocked should target the opposing attacker") {
            intents.spellTargetPolarities("Dazzling Beauty") shouldBe
                listOf(TargetPolarity.HARMFUL)
        }

        test("destroying a target and tracking its controller is removal") {
            CardIntentAnalyzer.analyze(cardRegistry.getCard("Kaervek's Purge")!!).tags shouldContain IntentTag.REMOVAL
        }

        test("a separate payment for each card in hand can still force discards") {
            CardIntentAnalyzer.analyze(cardRegistry.getCard("Sirocco")!!).tags shouldContain IntentTag.DISCARD
            intents.spellTargetPolarities("Sirocco") shouldBe listOf(TargetPolarity.HARMFUL)
        }

        test("a growing Aura that eventually destroys the host can enchant either side") {
            intents.spellTargetPolarities("Consuming Ferocity") shouldBe listOf(TargetPolarity.FLEXIBLE)
        }
    }
}
