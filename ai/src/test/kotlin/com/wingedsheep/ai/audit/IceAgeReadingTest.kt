package com.wingedsheep.ai.audit

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.mtg.sets.definitions.ice.cards.*
import com.wingedsheep.mtg.sets.definitions.lea.cards.Paralyze
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain

class IceAgeReadingTest : FunSpec({
    test("a target player's draw order and a random split both leave a choice of the next draw") {
        CardIntentAnalyzer.analyze(ElementalAugury).tags shouldContain IntentTag.CARD_SELECTION
        CardIntentAnalyzer.analyze(OrcishLibrarian).tags shouldContain IntentTag.CARD_SELECTION
    }

    test("paying to keep a creature on the battlefield differs from increasing the cost to cast it") {
        val tags = CardIntentAnalyzer.analyze(Musician).tags
        tags shouldContain IntentTag.UPKEEP_TAX
        tags shouldNotContain IntentTag.SPELL_TAX
    }

    test("stored mana can be spent later and stopping regeneration cannot kill a creature alone") {
        CardIntentAnalyzer.analyze(JeweledAmulet).tags shouldContain IntentTag.RAMP
        CardIntentAnalyzer.analyze(SoldeviGolem).tags shouldContain IntentTag.COMBAT_ENHANCEMENT
        val tags = CardIntentAnalyzer.analyze(BoneShaman).tags
        tags shouldContain IntentTag.COMBAT_ENHANCEMENT
        tags shouldNotContain IntentTag.REMOVAL
    }

    test("a creature's controller paying to untap it is a lock with a way out, not a boost") {
        val tags = CardIntentAnalyzer.analyze(Paralyze).tags
        tags shouldContain IntentTag.UNTAP_LOCK
        tags shouldNotContain IntentTag.COMBAT_ENHANCEMENT
        CardIntentAnalyzer.analyze(DanceOfTheDead).tags shouldContain IntentTag.UNTAP_LOCK
    }
})
