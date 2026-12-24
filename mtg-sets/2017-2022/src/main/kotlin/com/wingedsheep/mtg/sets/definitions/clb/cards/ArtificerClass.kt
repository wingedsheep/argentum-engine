package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ArtificerClass = card("Artificer Class") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Class"
    oracleText = "(Gain the next level as a sorcery to add its ability.)\n" +
        "The first artifact spell you cast each turn costs {1} less to cast.\n" +
        "{1}{U}: Level 2\n" +
        "When this Class becomes level 2, reveal cards from the top of your library until you reveal an " +
        "artifact card. Put that card into your hand and the rest on the bottom of your library in a " +
        "random order.\n" +
        "{5}{U}: Level 3\n" +
        "At the beginning of your end step, create a token that's a copy of target artifact you control."

    staticAbility {
        ability = ModifySpellCost(SpellCostTarget.YouCast(GameObjectFilter.Artifact), CostModification.ReduceGeneric(1))
        condition = Conditions.CompareAmounts(DynamicAmounts.spellsCastThisTurn(filter = GameObjectFilter.Artifact), ComparisonOperator.EQ, DynamicAmounts.fixed(0))
    }

    classLevel(2, "{1}{U}") {
        triggeredAbility {
            trigger = Triggers.self.enters()
            effect = Effects.Pipeline {
                val (artifact, cards) = gatherUntilMatch(GameObjectFilter.Artifact)
                reveal(cards)
                toHand(artifact)
                toLibraryBottom(exclude(cards, artifact), order = CardOrder.Random)
            }
        }
    }

    classLevel(3, "{5}{U}") {
        triggeredAbility {
            trigger = Triggers.you.beginningOf(Step.END)
            val t = target(TargetFilter(GameObjectFilter.Artifact.youControl()))
            effect = Effects.CreateTokenCopyOfTarget(t)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "663"
        artist = "Jim Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cf4e9335-06e3-4b27-8fd8-3e44ece89a36.jpg?1783922510"
        ruling("2022-06-10", "Gaining a level is a normal activated ability. It uses the stack and can be responded to.")
        ruling("2022-06-10", "Each Class starts with only the first of three class abilities. As the first level ability resolves, the Class becomes level 2 and gains the second class ability. As the second level ability resolves, the Class becomes level 3 and gains the third class ability.")
        ruling("2022-06-10", "Class is a returning enchantment type. Each Class has five abilities. The three in the major sections of its text box are class abilities. Class abilities can be static, activated, or triggered abilities. The other two are level abilities, one activated ability to advance the Class to level 2 and another to advance the Class to level 3.")
        ruling("2022-06-10", "You can't activate the first level ability of a Class unless that Class is level 1. Similarly, you can't activate the second level ability of a Class unless that Class is level 2.")
        ruling("2022-06-10", "Gaining a level won't remove abilities that a Class had at a previous level.")
        ruling("2022-06-10", "You can multiclass or even control multiple Class enchantments of the same class. Each Class permanent tracks its own level separately.")
    }
}
