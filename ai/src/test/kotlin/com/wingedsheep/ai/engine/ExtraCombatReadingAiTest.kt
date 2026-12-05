package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiCardRating
import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.mtg.sets.MtgSetCatalog
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

/**
 * An additional combat phase reads as [IntentTag.EXTRA_COMBAT]: World at War ("after the second main
 * phase this turn, there's an additional combat phase followed by an additional main phase"),
 * Relentless Assault ("after this main phase …") — and the draft heuristic prices it instead of
 * scoring the spell as a blank.
 */
class ExtraCombatReadingAiTest : FunSpec({

    val byName by lazy { MtgSetCatalog.all.flatMap { it.cards }.distinctBy { it.name }.associateBy { it.name } }
    fun card(name: String) = byName[name] ?: error("'$name' is not in the corpus")

    test("World at War's anchored extra combat reads as one, fully, and is priced") {
        CardIntentAnalyzer.analyze(card("World at War")).tags shouldContain IntentTag.EXTRA_COMBAT
        AiReadingAudit.audit(card("World at War")).map { it.key }.shouldBeEmpty()
        AiCardRating.of(card("World at War"), listOf("ROE")).intent.unrecognised shouldBe false
        withClue("the spell's heuristic term prices the extra combat, not zero") {
            LimitedCardRater.explain(card("World at War")).heuristic
                .filter { it.part.startsWith("Spell") }.maxOf { it.value } shouldBeGreaterThan 0.0
        }
    }

    test("an extra combat after this phase reads the same way") {
        CardIntentAnalyzer.analyze(card("Relentless Assault")).tags shouldContain IntentTag.EXTRA_COMBAT
        CardIntentAnalyzer.analyze(card("Aggravated Assault")).tags shouldContain IntentTag.EXTRA_COMBAT
    }
})
