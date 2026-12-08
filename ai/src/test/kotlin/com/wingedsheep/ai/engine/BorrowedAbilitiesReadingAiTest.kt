package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiCardRating
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * "Has all activated abilities of" cards off the battlefield — Skill Borrower's and Conspicuous
 * Snoop's top of library, Necrotic Ooze's graveyards — reads as [IntentTag.BORROWED_ABILITIES], and
 * "play with the top card of your library revealed" as [IntentTag.HIDDEN_INFO]. Unread, Skill
 * Borrower was "abilities not recognised" and rated as a vanilla 1/3.
 */
class BorrowedAbilitiesReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name)!!

    init {
        test("borrowing activated abilities from cards off the battlefield reads as borrowed abilities") {
            listOf("Skill Borrower", "Conspicuous Snoop", "Necrotic Ooze").forEach { name ->
                withClue(name) { CardIntentAnalyzer.analyze(card(name)).tags shouldContain IntentTag.BORROWED_ABILITIES }
            }
        }

        test("playing with the top card revealed reads as hidden information") {
            CardIntentAnalyzer.analyze(card("Skill Borrower")).tags shouldContain IntentTag.HIDDEN_INFO
        }

        test("Skill Borrower is no longer flagged 'abilities not recognised'") {
            AiCardRating.of(card("Skill Borrower"), listOf("ALA")).intent.unrecognised shouldBe false
        }
    }
}
