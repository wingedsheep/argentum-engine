package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.mtg.sets.definitions.chk.cards.GhostlyPrison
import com.wingedsheep.mtg.sets.definitions.nph.cards.NornsAnnex
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain

/**
 * "Creatures can't attack you unless their controller pays … for each of those creatures"
 * ([com.wingedsheep.sdk.scripting.AttackTax] — Ghostly Prison, Propaganda, Norn's Annex's {W/P})
 * reads as a shield over its controller, like Moat's outright attack lock.
 */
class AttackTaxReadingAiTest : FunSpec({

    test("a Phyrexian attack tax reads as protection") {
        CardIntentAnalyzer.analyze(NornsAnnex).tags shouldContain IntentTag.PROTECTION
    }

    test("a generic attack tax reads as protection") {
        CardIntentAnalyzer.analyze(GhostlyPrison).tags shouldContain IntentTag.PROTECTION
    }
})
