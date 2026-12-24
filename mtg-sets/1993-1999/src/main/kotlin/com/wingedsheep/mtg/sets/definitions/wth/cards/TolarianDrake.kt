package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val TolarianDrake = card("Tolarian Drake") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Drake"
    power = 2
    toughness = 4
    oracleText = "Flying\n" +
        "Phasing (This phases in or out before you untap during each of your untap steps. While it's " +
        "phased out, it's treated as though it doesn't exist.)"

    keywords(Keyword.FLYING, Keyword.PHASING)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "55"
        artist = "Mark Harrison"
        flavorText = "Many have been lost just in staring at its wings. What's seen differs from account to account, but madness is always part of the story."
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e04bba8a-48ee-4981-adc2-4f82c0f2c1bd.jpg?1783946738"
    }
}
