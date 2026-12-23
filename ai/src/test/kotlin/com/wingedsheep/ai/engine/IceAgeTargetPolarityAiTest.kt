package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class IceAgeTargetPolarityAiTest : ScenarioTestBase() {
    init {
        fun spell(expected: TargetPolarity, vararg names: String) = names.forEach { name ->
            test("$name reads its spell or enchant target as $expected") {
                TargetPolarityAnalyzer.forSpell(cardRegistry.requireCard(name)) shouldBe listOf(expected)
            }
        }

        fun activation(expected: TargetPolarity, vararg names: String) = names.forEach { name ->
            test("$name reads each activated target as $expected") {
                val card = cardRegistry.requireCard(name)
                card.script.activatedAbilities.isNotEmpty() shouldBe true
                for (ability in card.script.activatedAbilities) {
                    TargetPolarityAnalyzer.forAbility(card, ability) shouldBe listOf(expected)
                }
            }
        }

        spell(TargetPolarity.BENEFICIAL, "Fylgja", "Prismatic Ward", "Chromatic Armor", "Lure", "Venomous Breath")
        spell(TargetPolarity.HARMFUL, "Seizures", "Mind Whip", "Brand of Ill Omen", "Snowblind", "Winter's Chill")
        spell(TargetPolarity.FLEXIBLE, "Aggression", "Deflection", "Game of Chaos", "Portent", "Word of Undoing")
        activation(TargetPolarity.BENEFICIAL, "Balduvian Conjurer", "Barbarian Guides")
        activation(TargetPolarity.HARMFUL, "Musician", "Arcum's Whistle")
        activation(
            TargetPolarity.FLEXIBLE, "General Jarkeld", "Balduvian Shaman", "Elemental Augury", "Arcum's Weathervane"
        )
    }
}
