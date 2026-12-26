package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantSubtype
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.SetColors
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DralnusCrusade = card("Dralnu's Crusade") {
    manaCost = "{1}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Enchantment"
    oracleText = "All Goblins get +1/+1.\n" +
        "All Goblins are black and are Zombies in addition to their other creature types."

    val goblins = GroupFilter(GameObjectFilter.Permanent.withSubtype(Subtype.GOBLIN))

    staticAbility {
        ability = ModifyStats(1, 1, goblins)
    }

    staticAbility {
        ability = SetColors(setOf(Color.BLACK), goblins)
    }

    staticAbility {
        ability = GrantSubtype(Subtype.ZOMBIE.value, goblins)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "104"
        artist = "Arnie Swekel"
        flavorText = "\"Don't you agree that mogg intellects are improved by zombification?\"\n—Lord Dralnu"
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6a35d227-4489-4a0b-8f81-eb8e5949e1fc.jpg?1783945607"
        ruling("2022-12-08", "Under Dralnu's Crusade, Goblins are black only, not black in addition to any other colors. They are, however, Zombies in addition to their other creature types. As one enters the battlefield, it is already a black Goblin Zombie (and perhaps some other creature types) with +1/+1; it doesn't enter and then become a black Goblin Zombie and get +1/+1.")
    }
}
