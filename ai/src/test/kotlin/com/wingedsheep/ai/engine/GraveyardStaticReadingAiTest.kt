package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.mtg.sets.definitions.jud.cards.Anger
import com.wingedsheep.mtg.sets.definitions.jud.cards.Valor
import com.wingedsheep.mtg.sets.definitions.jud.cards.Wonder
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain

/**
 * The Judgment Incarnations grant their keyword from the graveyard ("As long as this card is in your
 * graveyard and you control a Plains, creatures you control have first strike"). The AI reads that
 * grant as it reads the same one on the battlefield; unread, the card was only its body.
 */
class GraveyardStaticReadingAiTest : FunSpec({

    test("a keyword granted from the graveyard is read by what it grants") {
        CardIntentAnalyzer.analyze(Valor).tags shouldContain IntentTag.COMBAT_ENHANCEMENT
        CardIntentAnalyzer.analyze(Anger).tags shouldContain IntentTag.COMBAT_ENHANCEMENT
        CardIntentAnalyzer.analyze(Wonder).tags shouldContain IntentTag.EVASION_GRANT
    }
})
