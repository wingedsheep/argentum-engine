package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

class CommanderTargetPolarityAiTest : ScenarioTestBase() {
    init {
        test("counters divided among the second group leave the destroyed permanent harmful") {
            val rhino = cardRegistry.requireCard("Rhino, Terrible Trampler")
            val ability = rhino.script.triggeredAbilities.single()
            TargetPolarityAnalyzer.forRequirements(ability.effect, ability.allTargetRequirements) shouldBe
                listOf(TargetPolarity.HARMFUL, TargetPolarity.BENEFICIAL)
        }

        test("an enchanted player's liability and an attacker's reward point in opposite directions") {
            for (name in listOf("Curse of Unbinding", "Maddening Hex", "Spectral Grasp")) {
                withClue(name) {
                    TargetPolarityAnalyzer.forSpell(cardRegistry.requireCard(name)) shouldBe listOf(TargetPolarity.HARMFUL)
                }
            }
            TargetPolarityAnalyzer.forSpell(cardRegistry.requireCard("Songbirds' Blessing")) shouldBe
                listOf(TargetPolarity.BENEFICIAL)
        }

        test("a Vow can strengthen our attacker or keep an opposing attacker away") {
            val vows = listOf(
                "Vow of Duty", "Vow of Flight", "Vow of Lightning",
                "Vow of Malice", "Vow of Torment", "Vow of Wildness",
            )
            for (name in vows) {
                withClue(name) {
                    TargetPolarityAnalyzer.forSpell(cardRegistry.requireCard(name)) shouldBe listOf(TargetPolarity.FLEXIBLE)
                }
            }
        }

        test("target slots remain readable through collections, costs, donations and Aura triggers") {
            val names = listOf(
                "Araumi of the Dead Tide",
                "Change of Plans",
                "Curse of Clinging Webs",
                "Curse of Unbinding",
                "Curse of the Restless Dead",
                "Disorienting Choice",
                "Eye of Nidhogg",
                "Flayer of Loyalties",
                "Gogo, Mysterious Mime",
                "Jhoira, Weatherlight Corsair",
                "Jon Irenicus, Shattered One",
                "Lonis, Cryptozoologist",
                "Maddening Hex",
                "Neyam Shai Murad",
                "Obscura Confluence",
                "Parnesse, the Subtle Brush",
                "Redemption Arc",
                "Renegade Bull",
                "Rhino, Terrible Trampler",
                "Scriv, the Obligator",
                "Selenia, the Cursed Heart",
                "Songbirds' Blessing",
                "Spectral Grasp",
                "Sudden Salvation",
                "Sword of Hearth and Home",
                "The Curse of Fenric",
                "The Flood of Mars",
                "The Sound of Drums",
                "The Wedding of River Song",
                "Uchuulon",
                "Wreck Hunter",
            )
            for (name in names) {
                withClue(name) {
                    AiReadingAudit.audit(cardRegistry.requireCard(name)) { cardRegistry.getCard(it) }
                        .filter { it.check == AiReadingAudit.Check.POLARITY } shouldBe emptyList()
                }
            }
        }
    }
}
