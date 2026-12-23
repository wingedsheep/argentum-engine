package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val MerfolkRaiders = card("Merfolk Raiders") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Soldier"
    power = 2
    toughness = 3
    oracleText = "Islandwalk (This creature can't be blocked as long as defending player controls an Island.)\n" +
        "Phasing (This phases in or out before you untap during each of your untap steps. While it's " +
        "phased out, it's treated as though it doesn't exist.)"

    keywords(Keyword.ISLANDWALK, Keyword.PHASING)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "75"
        artist = "Steve Luke"
        flavorText = "\"Turn your back for a second and they just vanish! As if they weren't shifty enough before.\"\n—Rhirhok, goblin archer"
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d0f34166-8946-4bcc-84af-3540c42ac7f7.jpg?1783947107"
    }
}
