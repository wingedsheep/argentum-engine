package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SuntouchedMyr = card("Suntouched Myr") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Myr"
    power = 0
    toughness = 0
    oracleText = "Sunburst (This creature enters with a +1/+1 counter on it for each color of mana spent to cast it.)"

    keywords(Keyword.SUNBURST)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "160"
        artist = "Greg Hildebrandt"
        flavorText = "As the fifth sun joins the other four, new abilities awaken in the creatures of Mirrodin."
        imageUri = "https://cards.scryfall.io/normal/front/0/7/07d6c82f-b943-435e-a716-a58ae30b3922.jpg?1783944372"
    }
}
