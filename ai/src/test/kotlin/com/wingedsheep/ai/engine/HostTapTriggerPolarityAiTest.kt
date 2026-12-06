package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.mtg.sets.definitions.lea.cards.PsychicVenom
import com.wingedsheep.mtg.sets.definitions.roe.cards.ContaminatedGround
import com.wingedsheep.mtg.sets.definitions.rtr.cards.ChronicFlooding
import com.wingedsheep.mtg.sets.definitions.som.cards.HandOfThePraetors
import com.wingedsheep.mtg.sets.definitions.som.cards.RelicPutrescence
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * "Whenever enchanted land becomes tapped, its controller loses 2 life" (Contaminated Ground) and
 * "… deals 2 damage to that land's controller" (Psychic Venom): a tax on the host's controller each
 * time they use it, so the Aura is a curse to cast on an opponent's land.
 */
class HostTapTriggerPolarityAiTest : FunSpec({

    test("an Aura draining its host's controller on tap reads harmful") {
        TargetPolarityAnalyzer.forSpell(ContaminatedGround) shouldBe listOf(TargetPolarity.HARMFUL)
        TargetPolarityAnalyzer.forSpell(PsychicVenom) shouldBe listOf(TargetPolarity.HARMFUL)
    }

    test("an Aura milling its host's controller on tap reads harmful") {
        TargetPolarityAnalyzer.forSpell(ChronicFlooding) shouldBe listOf(TargetPolarity.HARMFUL)
        val reading = AiReadingAudit.read(ChronicFlooding)
        withClue("$reading") { reading.readFully shouldBe true }
    }

    test("its controller's life loss is a clock on that player") {
        CardIntentAnalyzer.analyze(ContaminatedGround).tags shouldContain IntentTag.DAMAGE_TO_PLAYERS
    }

    test("Contaminated Ground reads fully") {
        val reading = AiReadingAudit.read(ContaminatedGround)
        withClue("$reading") { reading.readFully shouldBe true }
    }

    test("an Aura poisoning its host's controller on tap reads harmful (Relic Putrescence)") {
        TargetPolarityAnalyzer.forSpell(RelicPutrescence) shouldBe listOf(TargetPolarity.HARMFUL)
        val reading = AiReadingAudit.read(RelicPutrescence)
        withClue("$reading") { reading.readFully shouldBe true }
    }

    test("a poison counter on an opponent is a clock on that player") {
        CardIntentAnalyzer.analyze(RelicPutrescence).tags shouldContain IntentTag.DAMAGE_TO_PLAYERS
        CardIntentAnalyzer.analyze(HandOfThePraetors).tags shouldContain IntentTag.DAMAGE_TO_PLAYERS
    }
})
