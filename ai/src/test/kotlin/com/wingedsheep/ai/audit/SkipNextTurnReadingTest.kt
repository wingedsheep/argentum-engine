package com.wingedsheep.ai.audit

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.mtg.sets.MtgSetCatalog
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * "Skip your next turn" is a price (Magosi, the Waterveil banking an eon counter, Meditate's four
 * cards), needing no intent of its own; a turn an opponent skips (Ral Zarek, Guest Lecturer) is an
 * extra turn of ours by another name.
 */
class SkipNextTurnReadingTest : FunSpec({

    val byName by lazy { MtgSetCatalog.all.flatMap { it.cards }.associateBy { it.name } }
    fun card(name: String) = byName[name] ?: error("'$name' is not in the corpus")

    test("skipping our own next turn is the price of the ability, not an unread effect") {
        listOf("Magosi, the Waterveil", "Meditate").forEach { name ->
            withClue(name) { AiReadingAudit.read(card(name)).readFully shouldBe true }
        }
        withClue("Magosi's eon-counter payoff still reads as an extra turn") {
            CardIntentAnalyzer.analyze(card("Magosi, the Waterveil")).tags shouldContain IntentTag.EXTRA_TURN
        }
    }

    test("an opponent skipping their next turn reads as an extra turn for us") {
        CardIntentAnalyzer.analyze(card("Ral Zarek, Guest Lecturer")).tags shouldContain IntentTag.EXTRA_TURN
    }
})
