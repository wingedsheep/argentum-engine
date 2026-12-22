package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Breezekeeper = card("Breezekeeper") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Djinn"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Phasing (This phases in or out before you untap during each of your untap steps. While it's " +
        "phased out, it's treated as though it doesn't exist.)"

    keywords(Keyword.FLYING, Keyword.PHASING)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "27"
        artist = "Adam Rex"
        flavorText = "\"He blows a gust across the cliff to vanish in a breath of wind.\"\n—\"Song of the Wind Being\""
        imageUri = "https://cards.scryfall.io/normal/front/b/e/beaefa77-6e4a-4724-a443-fa6b45803db5.jpg?1783947002"
    }
}
