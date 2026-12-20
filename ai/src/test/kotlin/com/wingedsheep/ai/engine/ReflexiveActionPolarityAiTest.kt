package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.mtg.sets.definitions.iko.cards.BackForMore
import com.wingedsheep.mtg.sets.definitions.mkm.cards.CaseOfTheGatewayExpress
import com.wingedsheep.mtg.sets.definitions.thb.cards.CalixDestinysHand
import com.wingedsheep.mtg.sets.definitions.woe.cards.CurseOfTheWerefox
import com.wingedsheep.mtg.sets.tokens.PredefinedTokens
import com.wingedsheep.sdk.model.CardDefinition
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * The action half of "do this. When you do, …" runs against the ability's own target slots, so the
 * slots read by what the action does to them; the half that follows picks its own targets later.
 * Likewise "until target enchantment you control leaves the battlefield" wants a permanent of ours.
 */
class ReflexiveActionPolarityAiTest : FunSpec({
    // A Role is read by what its token definition does to the creature it enchants.
    val lookup = { name: String -> PredefinedTokens.allTokens.firstOrNull { it.name == name } }

    fun gaps(card: CardDefinition) =
        AiReadingAudit.read(card, lookup).abilities.flatMap { it.findings }.filter { !it.read }

    fun spellSlots(card: CardDefinition) = TargetPolarityAnalyzer.forSpell(card, lookup)

    test("a creature returned before it fights is ours to gain") {
        spellSlots(BackForMore) shouldBe listOf(TargetPolarity.BENEFICIAL)
        gaps(BackForMore) shouldBe emptyList()
    }

    test("a Role put on a creature before it fights helps that creature") {
        spellSlots(CurseOfTheWerefox) shouldBe listOf(TargetPolarity.BENEFICIAL)
        gaps(CurseOfTheWerefox) shouldBe emptyList()
    }

    test("an exile anchored to another permanent hurts the exiled one and wants the anchor on our side") {
        TargetPolarityAnalyzer.forAbility(CalixDestinysHand, CalixDestinysHand.script.activatedAbilities[1]) shouldBe
            listOf(TargetPolarity.HARMFUL, TargetPolarity.BENEFICIAL)
        gaps(CalixDestinysHand) shouldBe emptyList()
    }

    test("a Case solving itself is understood") {
        gaps(CaseOfTheGatewayExpress) shouldBe emptyList()
    }
})
