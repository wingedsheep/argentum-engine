package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain

/**
 * A tax on every caster that spares a class of spells — Lodestone Golem's "nonartifact spells cost
 * {1} more", Thalia, Guardian of Thraben's "noncreature spells cost {1} more". Unread, the static
 * was "abilities not recognised". Its controller builds around the spared class, so it is a hoser
 * that lands on the opponent and reads as SPELL_TAX; an unfiltered tax (Sphere of Resistance)
 * slows both sides alike and stays untagged.
 */
class SymmetricSpellTaxReadingAiTest : ScenarioTestBase() {

    private fun registered(name: String) = cardRegistry.getCard(name)!!

    init {
        test("a symmetric tax that spares a class of spells reads as a spell tax") {
            listOf("Lodestone Golem", "Thalia, Guardian of Thraben").forEach { name ->
                withClue(name) {
                    val intent = CardIntentAnalyzer.analyze(registered(name))
                    intent.tags shouldContain IntentTag.SPELL_TAX
                    intent.tags shouldNotContain IntentTag.OWN_SPELL_TAX
                }
            }
        }

        test("a mana minimum taxes cheap spells while sparing expensive ones") {
            val intent = CardIntentAnalyzer.analyze(registered("Trinisphere"))
            intent.tags shouldContain IntentTag.SPELL_TAX
            intent.tags shouldNotContain IntentTag.COST_REDUCER
        }

        test("an unfiltered tax on every caster earns no tag") {
            val sphere = card("Test Sphere") {
                manaCost = "{3}"
                typeLine = "Artifact"
                staticAbility {
                    ability = ModifySpellCost(
                        SpellCostTarget.AnyCaster(GameObjectFilter.Any),
                        CostModification.IncreaseGeneric(1)
                    )
                }
                metadata { rarity = Rarity.UNCOMMON }
            }
            CardIntentAnalyzer.analyze(sphere).tags shouldNotContain IntentTag.SPELL_TAX
        }
    }
}
