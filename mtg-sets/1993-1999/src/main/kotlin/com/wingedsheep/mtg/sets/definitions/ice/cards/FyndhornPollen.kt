package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val FyndhornPollen = card("Fyndhorn Pollen") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep {1} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "All creatures get -1/-0.\n" +
        "{1}{G}: All creatures get -1/-0 until end of turn."

    cumulativeUpkeep(ManaCost.parse("{1}"))

    staticAbility {
        ability = ModifyStats(-1, 0, GroupFilter.AllCreatures)
    }

    activatedAbility {
        cost = Costs.Mana("{1}{G}")
        effect = Patterns.Group.modifyStatsForAll(
            filter = GroupFilter.AllCreatures,
            power = -1,
            toughness = 0
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "245"
        artist = "Phil Foglio"
        flavorText = "\"I breathed deeply, and suddenly I knew not who or where I was.\"\n—Taaveti of Kelsinko, Elvish Hunter"
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3efbe59d-bebc-40b1-85ac-2e4c1ff3731e.jpg?1783947476"
    }
}
