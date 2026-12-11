package com.wingedsheep.ai.audit

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.mtg.sets.MtgSetCatalog
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * A draw replacement (`ReplaceNextDrawWithEffect`, either span) is read as what it does in the
 * draw's place, and a player slot it is aimed at is a curse on that player: Plagiarize ("until end
 * of turn, if target player would draw a card, instead that player skips that draw and you draw a
 * card") targets an opponent and is card draw; Words of Worship's next-draw shield is life gain and
 * Words of Wilding's a token maker. Unread, Plagiarize's slot was "can't tell if this helps or
 * hurts" and none of the three had an intent.
 */
class DrawReplacementReadingTest : FunSpec({

    fun card(name: String) = MtgSetCatalog.all.flatMap { it.cards }.first { it.name == name }

    test("Plagiarize aims at an opponent and reads as card draw") {
        val plagiarize = card("Plagiarize")
        AiReadingAudit.read(plagiarize).readFully shouldBe true
        TargetPolarityAnalyzer.forSpell(plagiarize) shouldBe listOf(TargetPolarity.HARMFUL)
        CardIntentAnalyzer.analyze(plagiarize).tags shouldContain IntentTag.DRAW
    }

    test("a next-draw shield reads as what it does instead") {
        mapOf("Words of Worship" to IntentTag.LIFEGAIN, "Words of Wilding" to IntentTag.TOKEN_MAKER).forEach { (name, tag) ->
            withClue(name) {
                AiReadingAudit.read(card(name)).readFully shouldBe true
                CardIntentAnalyzer.analyze(card(name)).tags shouldContain tag
            }
        }
    }
})
