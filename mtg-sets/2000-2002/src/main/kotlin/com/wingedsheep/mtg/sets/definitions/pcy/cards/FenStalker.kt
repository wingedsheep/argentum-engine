package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val FenStalker = card("Fen Stalker") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Nightstalker"
    power = 3
    toughness = 2
    oracleText = "This creature has fear as long as you control no untapped lands. (It can't be blocked except by " +
        "artifact creatures and/or black creatures.)"

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantKeyword(Keyword.FEAR, GroupFilter.source()),
            condition = Conditions.YouControl(GameObjectFilter.Land.untapped(), negate = true)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "64"
        artist = "Edward P. Beard, Jr."
        flavorText = "As silent as a shadow, and just as hard to flee."
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8e7d1125-7eb0-4065-bc2c-764689380fa8.jpg?1783945784"
    }
}
