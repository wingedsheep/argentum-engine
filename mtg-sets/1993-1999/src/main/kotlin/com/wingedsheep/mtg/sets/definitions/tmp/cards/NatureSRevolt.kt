package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AnimateLandGroup
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val NatureSRevolt = card("Nature's Revolt") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "All lands are 2/2 creatures that are still lands."

    staticAbility {
        ability = AnimateLandGroup(filter = GroupFilter.AllLands, power = 2, toughness = 2)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "240"
        artist = "Donato Giancola"
        flavorText = "\"One day the land will don the semblance of flesh and challenge even the plowshare's blade.\"\n—Oracle *en*-Vec"
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a70386c5-053a-46c4-b26d-c6f92f536bed.jpg?1783946616"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn’t matter how long the permanent has been a creature.")
    }
}
