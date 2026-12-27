package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantAdditionalTypesToGroup
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val Swampbenders = card("Swampbenders") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Druid Ally"
    oracleText = "Swampbenders's power and toughness are each equal to the number of Swamps on the battlefield.\n" +
        "Lands you control are Swamps in addition to their other types."

    dynamicStats(DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Land.withSubtype("Swamp")).count())

    staticAbility {
        ability = GrantAdditionalTypesToGroup(
            filter = GroupFilter(GameObjectFilter.Land.youControl()),
            addSubtypes = listOf("Swamp")
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "65"
        artist = "Fahmi Fauzi"
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b0a8ee49-7bb0-48e2-bc43-a2cfa0a7196c.jpg?1783904840"
        ruling("2025-10-02", "Land cards not on the battlefield aren't affected by Swampbenders's second ability.")
        ruling("2025-10-02", "Swampbenders's second ability causes each land on the battlefield you control to have the land type Swamp in addition to its other types. Any land that's a Swamp has the ability \"{T}: Add {B}.\" Nothing else changes about those lands, including their names, other subtypes, other abilities, and whether they're legendary, basic, or snow.")
    }
}
