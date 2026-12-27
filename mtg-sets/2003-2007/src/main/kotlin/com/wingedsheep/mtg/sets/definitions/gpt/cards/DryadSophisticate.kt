package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val DryadSophisticate = card("Dryad Sophisticate") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dryad"
    power = 2
    toughness = 1
    oracleText = "Nonbasic landwalk (This creature can't be blocked as long as defending player controls a nonbasic land.)"

    keywords(Keyword.NONBASIC_LANDWALK)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "83"
        artist = "Ron Spears"
        flavorText = "From Tin Street to the Outcast Mansions, she walks unbidden and unbound, her graceful silence never shaken by the riot of city life around her."
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0b5bf5ce-f7f8-47cb-abb8-f14ce5f1af67.jpg"
        ruling("2006-02-01", "\"Nonbasic landwalk\" means \"This creature can't be blocked as long as defending player controls a nonbasic land.\" A nonbasic land is any land that lacks the basic supertype, whether or not it has a basic land type (such as Island).")
    }
}
