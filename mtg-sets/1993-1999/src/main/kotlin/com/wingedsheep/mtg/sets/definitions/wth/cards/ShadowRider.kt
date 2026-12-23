package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val ShadowRider = card("Shadow Rider") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Knight"
    power = 3
    toughness = 3
    oracleText = "Flanking (Whenever a creature without flanking blocks this creature, the blocking creature gets " +
        "-1/-1 until end of turn.)"

    keywords(Keyword.FLANKING)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "79"
        artist = "Pete Venters"
        flavorText = "In its world of complete darkness, it has no shadows to fear."
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5bfdec24-e689-4cca-a546-a8f5d0929f8d.jpg?1783946732"
    }
}
