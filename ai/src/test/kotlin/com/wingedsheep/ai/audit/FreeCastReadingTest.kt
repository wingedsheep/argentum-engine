package com.wingedsheep.ai.audit

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.SynergyAxis
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.mtg.sets.MtgSetCatalog
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

class FreeCastReadingTest : FunSpec({
    fun card(name: String) = MtgSetCatalog.all.flatMap { it.cards }.first { it.name == name }

    test("the opponent may give up their spell or let us cast one") {
        val bluff = card("Brazen Bluff")
        TargetPolarityAnalyzer.forSpell(bluff) shouldBe listOf(TargetPolarity.HARMFUL)
        val tags = CardIntentAnalyzer.analyze(bluff).tags
        tags shouldContain IntentTag.COUNTERSPELL
        tags shouldContain IntentTag.FREE_SPELL
    }

    test("temporary spell exile on a flash creature does not require holding it for a spell") {
        for (name in listOf("Spell Queller", "Aven Interrupter")) {
            CardIntentAnalyzer.analyze(card(name)).tags shouldNotContain IntentTag.COUNTERSPELL
        }
    }

    test("only a restricted spell choice from hand asks the deck for spell fuel") {
        for (name in listOf("Omnispell Adept", "Wildfire Eternal", "Brazen Bluff")) {
            SynergyAxes.of(card(name)).rewards shouldContain SynergyAxis.SPELLS
        }
        for (name in listOf("Maelstrom Archangel", "Discover the Impossible", "Allure of the Unknown")) {
            SynergyAxes.of(card(name)).rewards shouldNotContain SynergyAxis.SPELLS
        }
    }

    test("repeatable free casts add value on a body and on an enchantment") {
        CardIntentAnalyzer.analyze(card("Omnispell Adept")).staticPriorValue shouldBe 1.5
        CardIntentAnalyzer.analyze(card("Descendants' Path")).staticPriorValue shouldBe 2.0
        val shared = CardIntentAnalyzer.analyze(card("Wild Evocation"))
        shared.tags shouldContain IntentTag.FREE_SPELL
        shared.staticPriorValue shouldBe 1.5
    }
})
