package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope

val IhsansShade = card("Ihsan's Shade") {
    manaCost = "{3}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Shade Knight"
    power = 5
    toughness = 5
    oracleText = "Protection from white"

    keywordAbility(KeywordAbility.Protection(ProtectionScope.Color(Color.WHITE)))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "53"
        artist = "Christopher Rush"
        flavorText = "\"Ihsan, the weak. Ihsan, the fallen. Ihsan, the betrayer. He has brought shame to the Serra Paladins where none existed before. May his suffering equal his betrayal.\"\n—Baris, Serra Inquisitor"
        imageUri = "https://cards.scryfall.io/normal/front/8/2/82351724-2814-4d9e-b065-bb72c761b2e7.jpg?1783947289"
    }
}
