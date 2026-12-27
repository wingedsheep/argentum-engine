package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val EarthSurge = card("Earth Surge") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Each land gets +2/+2 as long as it's a creature."

    staticAbility {
        ability = ModifyStats(2, 2, GroupFilter(GameObjectFilter.Land and GameObjectFilter.Creature))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "84"
        artist = "Luca Zontini"
        flavorText = "\"Some gardeners sing to plants. I tell them stories—stories of how they once ruled the world, of the mortals who destroyed their kind, and of revenge.\"\n—Bougrat, druid of the Cult of Yore"
        imageUri = "https://cards.scryfall.io/normal/front/3/2/325503ee-ea62-459b-a58a-53fb3c1ef027.jpg"
        ruling("2006-02-01", "Earth Surge gives the bonus to each permanent that has both the \"land\" and \"creature\" types. It doesn't turn lands into creatures.")
    }
}
