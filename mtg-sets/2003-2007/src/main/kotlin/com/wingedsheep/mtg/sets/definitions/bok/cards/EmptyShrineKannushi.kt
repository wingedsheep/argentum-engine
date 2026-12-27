package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantProtection
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val EmptyShrineKannushi = card("Empty-Shrine Kannushi") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 1
    oracleText = "This creature has protection from each color among permanents you control."

    for (color in Color.entries) {
        staticAbility {
            condition = Conditions.YouControl(GameObjectFilter.Permanent.withColor(color))
            ability = GrantProtection(color, GroupFilter.source())
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "2"
        artist = "Ron Spears"
        flavorText = "\"Crease the folds, bend the paper, turn the spirits, shield the soul.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/6/86c2e405-afe2-4de2-9e45-c5f357d788ac.jpg?1783944216"
    }
}
