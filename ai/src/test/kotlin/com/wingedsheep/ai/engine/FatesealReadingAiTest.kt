package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * Fateseal (`Patterns.Library.fateseal`) — look at an opponent's top cards and put any of them on
 * the bottom of that library: scry pointed at their draws, read as card selection. "All Slivers have
 * 'When this permanent enters, you may fateseal 1'" (Mesmeric Sliver) is a trigger the holder's
 * controller wants, so the Sliver lord reads as what it grants; Spin into Myth's fateseal after its
 * removal is skipped by the audit as a scry would be.
 */
class FatesealReadingAiTest : ScenarioTestBase() {
    init {
        test("a granted fateseal trigger reads as card selection for its holder") {
            val sliver = cardRegistry.getCard("Mesmeric Sliver")!!
            val grant = sliver.script.staticAbilities.filterIsInstance<GrantTriggeredAbility>().single()
            TargetPolarityAnalyzer.grantedTriggerPolarity(grant.ability) shouldBe TargetPolarity.BENEFICIAL
            CardIntentAnalyzer.analyze(sliver).tags shouldContain IntentTag.CARD_SELECTION
        }

        test("fateseal after a removal spell is read like a scry") {
            val spin = cardRegistry.getCard("Spin into Myth")!!
            CardIntentAnalyzer.analyze(spin).tags shouldContain IntentTag.CARD_SELECTION
            withClue(AiReadingAudit.read(spin).toString()) { AiReadingAudit.read(spin).readFully shouldBe true }
        }
    }
}
