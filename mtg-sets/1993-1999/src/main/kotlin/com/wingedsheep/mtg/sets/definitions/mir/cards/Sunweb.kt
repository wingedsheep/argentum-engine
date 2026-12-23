package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanOnlyBlockCreaturesWith
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Sunweb = card("Sunweb") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Wall"
    power = 5
    toughness = 6
    oracleText = "Defender (This creature can't attack.)\n" +
        "Flying\n" +
        "This creature can't block creatures with power 2 or less."

    keywords(Keyword.DEFENDER, Keyword.FLYING)

    staticAbility {
        ability = CanOnlyBlockCreaturesWith(GameObjectFilter.Creature.powerAtLeast(3))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "42"
        artist = "Dan Frazier"
        flavorText = "\"There is no sweeter music than the wails of a dying dragon.\"\n—Rashida Scalebane"
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4b4dc838-3022-42f1-bc92-8e8358c27ea4.jpg?1783947115"
    }
}
