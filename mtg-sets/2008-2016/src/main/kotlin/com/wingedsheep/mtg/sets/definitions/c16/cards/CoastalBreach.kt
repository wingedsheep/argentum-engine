package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val CoastalBreach = card("Coastal Breach") {
    manaCost = "{6}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Undaunted (This spell costs {1} less to cast for each opponent.)\n" +
        "Return all nonland permanents to their owners' hands."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(
                CostReductionSource.Dynamic(DynamicAmounts.playerCount()),
            ),
        )
    }

    spell {
        effect = Patterns.Group.returnAllToHand(GroupFilter(GameObjectFilter.NonlandPermanent))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Titus Lunter"
        flavorText = "The sea filled the villagers' nets until the day it cast its own."
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bf8b550a-c86f-4684-a4f6-14e75172324f.jpg?1796730400"
        ruling("2016-11-08", "Effects that reduce what you pay to cast a spell don’t affect its mana value.")
        ruling("2016-11-08", "Causing an opponent to lose the game after you’ve announced that you’re casting a spell with undaunted and determined its total cost won’t cause you to have to pay more mana.")
    }
}
