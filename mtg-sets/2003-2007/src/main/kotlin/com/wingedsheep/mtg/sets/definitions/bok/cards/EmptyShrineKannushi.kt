package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantProtectionFromControlledColors
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val EmptyShrineKannushi = card("Empty-Shrine Kannushi") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 1
    oracleText = "This creature has protection from each color among permanents you control."

    staticAbility {
        ability = GrantProtectionFromControlledColors(filter = GroupFilter.source())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "2"
        artist = "Ron Spears"
        flavorText = "\"Crease the folds, bend the paper, turn the spirits, shield the soul.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/6/86c2e405-afe2-4de2-9e45-c5f357d788ac.jpg?1783944216"
    }
}
