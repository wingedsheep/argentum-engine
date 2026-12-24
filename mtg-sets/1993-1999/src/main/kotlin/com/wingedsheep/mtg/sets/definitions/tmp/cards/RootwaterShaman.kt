package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantFlashToSpellType

val RootwaterShaman = card("Rootwater Shaman") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Shaman"
    power = 2
    toughness = 2
    oracleText = "You may cast Aura spells with enchant creature as though they had flash."

    staticAbility {
        ability = GrantFlashToSpellType(
            filter = GameObjectFilter.Enchantment.withSubtype("Aura"),
            controllerOnly = true,
            enchantFilter = GameObjectFilter.Creature
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "84"
        artist = "Paolo Parente"
        flavorText = "\"Ugh! When did orcs and fish start having kids?\"\n—Gerrard of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/c/a/caa1b84b-efda-4324-9106-0d1d00385cdc.jpg?1783946651"
    }
}
