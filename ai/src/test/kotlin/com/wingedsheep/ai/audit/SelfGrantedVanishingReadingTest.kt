package com.wingedsheep.ai.audit

import com.wingedsheep.mtg.sets.MtgSetCatalog
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Maelstrom Djinn's "when this creature is turned face up, put two time counters on it and it gains
 * vanishing": the vanishing it gives itself is the price of its body, read like a printed
 * Vanishing N, so the face-up trigger is read whole.
 */
class SelfGrantedVanishingReadingTest : FunSpec({

    test("a permanent giving itself vanishing is read as the price of its body") {
        val djinn = MtgSetCatalog.all.flatMap { it.cards }.first { it.name == "Maelstrom Djinn" }
        AiReadingAudit.read(djinn).readFully shouldBe true
    }
})
