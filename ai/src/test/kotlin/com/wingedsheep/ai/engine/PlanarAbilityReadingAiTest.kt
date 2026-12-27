package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

class PlanarAbilityReadingAiTest : ScenarioTestBase() {
    private fun trigger(name: String, index: Int = 0) =
        cardRegistry.requireCard(name).script.triggeredAbilities[index]

    init {
        test("a face-down creature from an opponent's graveyard belongs on our side") {
            val ability = trigger("The Moonbase")
            val targets = ability.allTargetRequirements
            TargetPolarityAnalyzer.forRequirements(ability.effect, targets) shouldBe listOf(TargetPolarity.BENEFICIAL)
            TargetPolarityAnalyzer.takenSlots(ability.effect, targets) shouldBe setOf(0)
            val tags = CardIntentAnalyzer.analyzeEffect(ability.effect, targets).tags
            tags shouldContain IntentTag.TOKEN_MAKER
            (IntentTag.RECURSION in tags) shouldBe false
        }

        test("a direct goad and goading one creature per opponent both restrict the target") {
            for (name in listOf("Bowie Base One", "Ood Sphere")) {
                val ability = trigger(name)
                withClue(name) {
                    TargetPolarityAnalyzer.forRequirements(ability.effect, ability.allTargetRequirements) shouldBe
                        listOf(TargetPolarity.HARMFUL)
                }
            }
        }

        test("a counter or evasion in return for goad calls for comparing the combat outcomes") {
            for (name in listOf("Bhaal, Lord of Murder", "Sly Instigator", "The Master, Mesmerist")) {
                val script = cardRegistry.requireCard(name).script
                val (effect, targets) = script.activatedAbilities.firstOrNull()?.let {
                    it.effect to it.targetRequirements
                } ?: script.triggeredAbilities.single().let { it.effect to it.allTargetRequirements }
                withClue(name) {
                    TargetPolarityAnalyzer.forRequirements(effect, targets) shouldBe listOf(TargetPolarity.FLEXIBLE)
                }
            }
        }

        test("a plane's triggered benefits can be read separately from its static abilities") {
            fun reads(name: String, index: Int, tag: IntentTag) {
                val ability = trigger(name, index)
                withClue(name) {
                    CardIntentAnalyzer.analyzeEffect(ability.effect, ability.allTargetRequirements).tags shouldContain tag
                }
            }
            reads("Singing Towers of Darillium", 0, IntentTag.FREE_SPELL)
            reads("The Dining Car", 2, IntentTag.COST_REDUCER)
            reads("The Doctor's Tomb", 0, IntentTag.LIFEGAIN)
            reads("Temple of Atropos", 0, IntentTag.DRAW)
            reads("Bad Wolf Bay", 1, IntentTag.SYMMETRIC_RULE)
            AiReadingAudit.read(cardRegistry.requireCard("The Doctor's Childhood Barn")).readFully shouldBe true
        }
    }
}
