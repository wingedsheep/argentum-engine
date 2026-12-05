package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Goliath Sphinx
 * {5}{U}{U}
 * Creature — Sphinx
 * 8/7
 * Flying
 */
val GoliathSphinx = card("Goliath Sphinx") {
    manaCost = "{5}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Sphinx"
    power = 8
    toughness = 7
    oracleText = "Flying"

    keywords(Keyword.FLYING)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Greg Staples"
        flavorText = "He makes his home on the tallest mountain in Sejiri, where the vista is as endless as his patience."
        imageUri = "https://cards.scryfall.io/normal/front/8/6/864a792b-ad04-4892-92d9-0f6abe3759e8.jpg"
    }
}
