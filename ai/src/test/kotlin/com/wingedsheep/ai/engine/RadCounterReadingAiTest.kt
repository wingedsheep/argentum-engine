package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.mtg.sets.definitions.pip.cards.MirelurkQueen
import com.wingedsheep.mtg.sets.definitions.pip.cards.NightkinAmbusher
import com.wingedsheep.mtg.sets.definitions.pip.cards.TheMasterTranscendent
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * "Target player gets two rad counters" (The Master, Transcendent): each one mills that player a card
 * and costs them 1 life for a nonland milled, so the trigger is aimed at an opponent.
 */
class RadCounterReadingAiTest : FunSpec({
    test("rad counters on a target player read harmful") {
        for (card in listOf(TheMasterTranscendent, MirelurkQueen, NightkinAmbusher)) withClue(card.name) {
            val trigger = card.script.triggeredAbilities.first { it.targetRequirement != null }
            TargetPolarityAnalyzer.forRequirements(trigger.effect, listOfNotNull(trigger.targetRequirement)) shouldBe listOf(TargetPolarity.HARMFUL)
            AiReadingAudit.read(card).readFully shouldBe true
        }
    }
})
