package com.wingedsheep.ai.audit

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.mtg.sets.definitions.all.cards.*
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

class AlliancesReadingTest : FunSpec({
    test("returning selected graveyard cards distinguishes recovery from disrupting opposing draws") {
        TargetPolarityAnalyzer.forSpell(Reinforcements) shouldBe listOf(TargetPolarity.BENEFICIAL)
        TargetPolarityAnalyzer.forSpell(Misinformation) shouldBe listOf(TargetPolarity.HARMFUL)
        CardIntentAnalyzer.analyze(Reinforcements).tags shouldContain IntentTag.RECURSION
        CardIntentAnalyzer.analyze(Misinformation).tags shouldContain IntentTag.GRAVEYARD_HATE
    }

    test("making blockers pay protects the enchanted attacker") {
        TargetPolarityAnalyzer.forSpell(AwesomePresence) shouldBe listOf(TargetPolarity.BENEFICIAL)
    }

    test("targeted shuffle can reset either player's library") {
        val card = SoldierOfFortune
        TargetPolarityAnalyzer.forAbility(card, card.script.activatedAbilities.single()) shouldBe listOf(TargetPolarity.FLEXIBLE)
        CardIntentAnalyzer.analyze(card).tags shouldContain IntentTag.CARD_SELECTION
    }
})
