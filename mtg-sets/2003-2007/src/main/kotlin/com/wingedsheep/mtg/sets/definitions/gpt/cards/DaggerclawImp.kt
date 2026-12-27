package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock

val DaggerclawImp = card("Daggerclaw Imp") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Imp"
    power = 3
    toughness = 1
    oracleText = "Flying\n" +
        "This creature can't block."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = CantBlock()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "48"
        artist = "Pete Venters"
        flavorText = "The Simic use the claws as scalpels, while the Rakdos use them for tattooing and torture. The Gruul use them to pick their teeth after lunching on the rest of the carcass."
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2d285981-f342-4679-a199-cf5d003407e8.jpg"
    }
}
