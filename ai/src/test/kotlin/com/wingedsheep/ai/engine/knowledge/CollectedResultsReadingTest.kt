package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.LimitedCardRater
import com.wingedsheep.mtg.sets.definitions.fic.cards.SummonEsperValigarmanda
import com.wingedsheep.mtg.sets.definitions.khm.cards.KingNarfisBetrayal
import com.wingedsheep.mtg.sets.definitions.mh3.cards.KozilekTheBrokenReality
import com.wingedsheep.mtg.sets.definitions.rna.cards.RakdosTheShowstopper
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

class CollectedResultsReadingTest : FunSpec({
    test("the group marked for later destruction includes our side") {
        val card = RakdosTheShowstopper
        CardIntentAnalyzer.analyze(card).tags shouldContain IntentTag.SWEEPER
        CardIntentAnalyzer.sweepsOwnSide(card) shouldBe true
        LimitedCardRater.heuristicRate(card) shouldBeGreaterThan 4.0
        AiReadingAudit.audit(card) shouldBe emptyList()
    }

    test("picks exiled after the loop come from the visited graveyards") {
        for (card in listOf(KingNarfisBetrayal, SummonEsperValigarmanda)) {
            val tags = CardIntentAnalyzer.analyze(card).tags
            tags shouldContain IntentTag.RECURSION
            tags shouldNotContain IntentTag.GRAVEYARD_HATE
            AiReadingAudit.audit(card) shouldBe emptyList()
        }
    }

    test("exiling picks without a later cast takes them away for good") {
        val effect = Effects.Pipeline {
            val picked = collectFrom(Player.Each) {
                chooseExactly(1, gather(CardSource.FromZone(Zone.GRAVEYARD)))
            }
            exile(picked, linkToSource = true)
        }
        CardIntentAnalyzer.pipelineTags(effect) shouldContain IntentTag.GRAVEYARD_HATE
    }

    test("an unrelated graveyard gather does not change the provenance of the published slot") {
        val effect = Effects.Pipeline {
            val hands = collectFrom(Player.Each) {
                gather(CardSource.FromZone(Zone.GRAVEYARD))
                gather(CardSource.FromZone(Zone.HAND))
            }
            exile(hands)
        }
        CardIntentAnalyzer.pipelineTags(effect) shouldNotContain IntentTag.GRAVEYARD_HATE
    }

    test("each targeted player can trade cards in hand for bodies") {
        val trigger = KozilekTheBrokenReality.script.triggeredAbilities.single()
        TargetPolarityAnalyzer.forRequirements(trigger.effect, trigger.allTargetRequirements) shouldBe
            listOf(TargetPolarity.FLEXIBLE)
        AiReadingAudit.audit(KozilekTheBrokenReality) shouldBe emptyList()
    }
})
