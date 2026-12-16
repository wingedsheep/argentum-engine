package com.wingedsheep.ai.audit

import com.wingedsheep.mtg.sets.MtgSetCatalog
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Dust of Moments' modes — "remove two time counters from each permanent and each suspended card",
 * "put two time counters on each permanent with a time counter on it and each suspended card" —
 * gather each zone and walk the collections with Timebender's two-sided time-counter move. The
 * gathers only name what the loops walk, so the modes need no intent, as Timebender's targeted
 * modes don't: whose pile gains or loses a turn is the cast's simulation's call.
 */
class GatheredCollectionLoopReadingTest : FunSpec({

    test("a mode walking gathered cards with steps that need no intent is read") {
        val dust = MtgSetCatalog.all.flatMap { it.cards }.first { it.name == "Dust of Moments" }
        AiReadingAudit.read(dust).readFully shouldBe true
    }
})
