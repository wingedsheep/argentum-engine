package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedIfDefenderControls
import com.wingedsheep.sdk.scripting.GameObjectFilter

val BubblingBeebles = card("Bubbling Beebles") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Beeble"
    power = 3
    toughness = 3
    oracleText = "This creature can't be blocked as long as defending player controls an enchantment."

    staticAbility {
        ability = CantBeBlockedIfDefenderControls(GameObjectFilter.Enchantment)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "29"
        artist = "Jeff Miracola"
        flavorText = "\"Chancellor Rayne canceled the annual beeble roast. I should have married a crueler woman.\"\n—Barrin"
        imageUri = "https://cards.scryfall.io/normal/front/0/0/002cf7d8-3fc2-48eb-a727-a1ce5a049665.jpg?1783946080"
    }
}
