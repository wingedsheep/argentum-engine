package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope

val TelJiladOutrider = card("Tel-Jilad Outrider") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Warrior"
    power = 3
    toughness = 1
    oracleText = "Protection from artifacts"

    keywordAbility(KeywordAbility.Protection(ProtectionScope.CardType("Artifact")))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "87"
        artist = "Paolo Parente"
        flavorText = "\"When the levelers come again, we shall be ready for them.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1d811d8f-437b-4c9f-8ea2-c85590a07935.jpg?1783944433"
    }
}
