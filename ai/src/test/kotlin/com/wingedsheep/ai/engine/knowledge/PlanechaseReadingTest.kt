package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.mtg.sets.definitions.dsc.cards.YourOwnFaceMocksYou
import com.wingedsheep.mtg.sets.definitions.moc.cards.GlimmervoidBasin
import com.wingedsheep.mtg.sets.definitions.moc.cards.IsleOfVesuva
import com.wingedsheep.mtg.sets.definitions.moc.cards.Jund
import com.wingedsheep.mtg.sets.definitions.moc.cards.Littjara
import com.wingedsheep.mtg.sets.definitions.moc.cards.TheWilds
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

class PlanechaseReadingTest : FunSpec({
    for (plane in listOf(Jund, Littjara)) {
        test("${plane.name} offers lasting creature growth") {
            CardIntentAnalyzer.analyze(plane).tags shouldContain IntentTag.PUMP
            AiReadingAudit.read(plane).readFully shouldBe true
        }
    }

    for ((card, polarity) in listOf(
        TheWilds to TargetPolarity.HARMFUL,
        IsleOfVesuva to TargetPolarity.HARMFUL,
        GlimmervoidBasin to TargetPolarity.HARMFUL,
        YourOwnFaceMocksYou to TargetPolarity.FLEXIBLE,
    )) {
        test("${card.name} reads which player benefits from the chosen targets") {
            val trigger = card.script.triggeredAbilities.last()
            val targets = listOfNotNull(trigger.targetRequirement) + trigger.additionalTargetRequirements
            TargetPolarityAnalyzer.forRequirements(trigger.effect, targets, source = card) shouldBe listOf(polarity)
            AiReadingAudit.read(card).readFully shouldBe true
        }
    }
})
