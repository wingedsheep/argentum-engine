package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Mindwrack Liege
 * {3}{U/R}{U/R}{U/R}
 * Creature — Horror
 * 4/4
 * Other blue creatures you control get +1/+1.
 * Other red creatures you control get +1/+1.
 * {U/R}{U/R}{U/R}{U/R}: You may put a blue or red creature card from your hand onto the battlefield.
 */
val MindwrackLiege = card("Mindwrack Liege") {
    manaCost = "{3}{U/R}{U/R}{U/R}"
    colorIdentity = "UR"
    typeLine = "Creature — Horror"
    power = 4
    toughness = 4
    oracleText = "Other blue creatures you control get +1/+1.\n" +
        "Other red creatures you control get +1/+1.\n" +
        "{U/R}{U/R}{U/R}{U/R}: You may put a blue or red creature card from your hand onto the battlefield."

    // Other blue creatures you control get +1/+1.
    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 1,
            filter = GroupFilter(
                GameObjectFilter.Creature.withColor(Color.BLUE).youControl(),
                excludeSelf = true
            )
        )
    }

    // Other red creatures you control get +1/+1.
    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 1,
            filter = GroupFilter(
                GameObjectFilter.Creature.withColor(Color.RED).youControl(),
                excludeSelf = true
            )
        )
    }

    activatedAbility {
        cost = Costs.Mana("{U/R}{U/R}{U/R}{U/R}")
        effect = Patterns.Hand.putFromHand(
            filter = GameObjectFilter.Creature.withAnyColor(Color.BLUE, Color.RED)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "104"
        artist = "Richard Whitters"
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0b412a60-b49e-42ea-9547-03e4ef44ffea.jpg?1783942672"
        ruling("2008-08-01", "The abilities are separate and cumulative. If another creature you control is both of the listed colors, it will get a total of +2/+2.")
    }
}
