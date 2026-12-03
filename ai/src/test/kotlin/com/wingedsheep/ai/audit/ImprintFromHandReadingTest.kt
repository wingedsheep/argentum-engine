package com.wingedsheep.ai.audit

import com.wingedsheep.ai.audit.AiReadingAudit.Check
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.mtg.sets.MtgSetCatalog
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

/**
 * Imprint out of our own hand — Semblance Anvil's and Chrome Mox's "you may exile a nonland card
 * from your hand", linked to the source — is the price of the source's linked abilities, which
 * carry the card's purpose: it needs no intent, and must never read as the hand disruption
 * ([IntentTag.DISCARD]) an opponent-hand exile (Pick the Brain) is.
 */
class ImprintFromHandReadingTest : FunSpec({

    val byName by lazy { MtgSetCatalog.all.flatMap { it.cards }.associateBy { it.name } }
    fun card(name: String) = byName[name] ?: error("'$name' is not in the corpus")

    test("imprinting from our own hand needs no intent, and is not disruption") {
        for (name in listOf("Semblance Anvil", "Chrome Mox")) {
            withClue(name) {
                val imprinter = card(name)
                val reading = AiReadingAudit.read(imprinter)
                val intent = reading.abilities.first().findings.single { it.check == Check.INTENT }
                intent.read shouldBe true
                intent.reason shouldContain "imprints a card from its controller's own hand"
                CardIntentAnalyzer.analyze(imprinter).tags shouldNotContain IntentTag.DISCARD
            }
        }
        withClue("an opponent's hand stays disruption") {
            CardIntentAnalyzer.analyze(card("Pick the Brain")).tags shouldContain IntentTag.DISCARD
        }
    }
})
