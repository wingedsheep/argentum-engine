package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope

val YavimayaScion = card("Yavimaya Scion") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Treefolk"
    power = 4
    toughness = 4
    oracleText = "Protection from artifacts"

    keywordAbility(KeywordAbility.Protection(ProtectionScope.CardType("Artifact")))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "119"
        artist = "DiTerlizzi"
        flavorText = "Each time the saw blade bit, the tree spat it out."
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a2f80036-1058-4513-8549-0557df9b5d61.jpg?1783946225"
    }
}
