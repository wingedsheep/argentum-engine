package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanOnlyBlockCreaturesWith
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Skywinder Drake
 * {2}{U}
 * Creature — Drake
 * 3 / 1
 *
 * Flying
 * This creature can block only creatures with flying.
 */
val SkywinderDrake = card("Skywinder Drake") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Drake"
    oracleText = "Flying\nThis creature can block only creatures with flying."
    power = 3
    toughness = 1

    keywords(Keyword.FLYING)

    staticAbility {
        ability = CanOnlyBlockCreaturesWith(blockerFilter = GameObjectFilter.Creature.withKeyword(Keyword.FLYING))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "75"
        artist = "Dan Murayama Scott"
        flavorText = "It's so light and fragile that it can glide where the air is thinnest."
        imageUri = "https://cards.scryfall.io/normal/front/6/2/628213e9-bde9-43fd-a0d9-8c7fb17be879.jpg"
    }
}
