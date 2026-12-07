package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.mtg.sets.definitions.arb.cards.StormcallersBoon
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * A permanent's own "when you cast this spell" trigger (cascade on Stormcaller's Boon) fires once,
 * from the stack, before the permanent is on the battlefield. Read as a battlefield trigger that can
 * fire again, the Boon sat on the board as a repeatable card-draw engine worth far more than its
 * one-shot "sacrifice: creatures you control gain flying".
 */
class CastTriggerPermanentReadingAiTest : FunSpec({

    test("a permanent's cascade is not a repeatable draw engine on the battlefield") {
        val intent = CardIntentAnalyzer.analyze(StormcallersBoon)
        intent.repeatable shouldBe false
        intent.repeatableTags shouldNotContain IntentTag.DRAW
    }
})
