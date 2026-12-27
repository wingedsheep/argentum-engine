package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.soulshift
import com.wingedsheep.sdk.model.Rarity

val ToriiWatchward = card("Torii Watchward") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spirit"
    power = 3
    toughness = 3
    oracleText = "Vigilance (Attacking doesn't cause this creature to tap.)\n" +
        "Soulshift 4 (When this creature dies, you may return target Spirit card with mana value 4 or less from your graveyard to your hand.)"

    keywords(Keyword.VIGILANCE)
    soulshift(4)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "30"
        artist = "Jeff Miracola"
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b8ec0916-f320-4fad-9ec5-99aeecfda0e3.jpg?1783944166"
    }
}
