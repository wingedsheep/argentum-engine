package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val AardvarkSloth = card("Aardvark Sloth") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Sloth Beast"
    power = 3
    toughness = 3
    oracleText = "Lifelink (Damage dealt by this creature also causes you to gain that much life.)"

    keywords(Keyword.LIFELINK)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "212"
        artist = "Ionomycin"
        flavorText = "Even Firebenders hate fire ants, so the Sun Warriors ensure the sloths are free to eat their fill."
        imageUri = "https://cards.scryfall.io/normal/front/e/1/e16365a2-4969-4ad5-af95-9dd2d0499f06.jpg?1783904787"
    }
}
