package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val TeferisDrake = card("Teferi's Drake") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Drake"
    power = 3
    toughness = 2
    oracleText = "Flying\n" +
        "Phasing (This phases in or out before you untap during each of your untap steps. While it's " +
        "phased out, it's treated as though it doesn't exist.)"

    keywords(Keyword.FLYING, Keyword.PHASING)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "97"
        artist = "Kari Johnson"
        flavorText = "\"We threw dried fruit to the drakes that rode the air, streaming along the *Weatherlight'*s side as we sailed amidst the clouds.\"\n—Sisay, Captain of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/c/2/c24823df-5651-4578-a0c8-f9f52f66abe4.jpg?1783947102"
    }
}
