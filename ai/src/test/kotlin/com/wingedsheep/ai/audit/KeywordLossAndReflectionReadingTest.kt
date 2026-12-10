package com.wingedsheep.ai.audit

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.mtg.sets.MtgSetCatalog
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * Shadowmoor's keyword loss, two-target counter and Reflections:
 * - Kinscaer Harpoonist's "target creature loses flying" mirrors a flying grant — it hurts the target.
 * - Put Away's "counter target spell" still aims at the spell slot beside its graveyard target.
 * - Thought Reflection's draw-two replacement is a draw engine; Mana Reflection's doubling is ramp.
 */
class KeywordLossAndReflectionReadingTest : FunSpec({

    val cards = MtgSetCatalog.all.flatMap { it.cards }
    fun card(name: String) = cards.first { it.name == name }

    test("losing flying is harmful to the targeted creature") {
        val harpoonist = card("Kinscaer Harpoonist")
        AiReadingAudit.read(harpoonist).readFully shouldBe true
        val trigger = harpoonist.script.triggeredAbilities.single()
        TargetPolarityAnalyzer.forRequirements(trigger.effect, listOfNotNull(trigger.targetRequirement)) shouldBe
            listOf(TargetPolarity.HARMFUL)
    }

    test("a counter beside a graveyard target aims at the spell slot") {
        val putAway = card("Put Away")
        AiReadingAudit.read(putAway).readFully shouldBe true
        TargetPolarityAnalyzer.forSpell(putAway)[0] shouldBe TargetPolarity.HARMFUL
    }

    test("a draw-more replacement is draw and a mana multiplier is ramp") {
        CardIntentAnalyzer.analyze(card("Thought Reflection")).tags shouldContain IntentTag.DRAW
        CardIntentAnalyzer.analyze(card("Mana Reflection")).tags shouldContain IntentTag.RAMP
    }
})
