package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Whip-Spine Drake
 * {3}{U}{U}
 * Creature — Drake
 * 3/3
 *
 * Flying
 * Morph {2}{W} (You may cast this card face down as a 2/2 creature for {3}. Turn it face up any time for its morph cost.)
 */
val WhipSpineDrake = card("Whip-Spine Drake") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "UW"
    typeLine = "Creature — Drake"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Morph {2}{W} (You may cast this card face down as a 2/2 creature for {3}. Turn it face up any time for its morph cost.)"

    keywords(Keyword.FLYING)
    morph = "{2}{W}"

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "62"
        artist = "Eric Fortune"
        flavorText = "\"I swear the clouds were created just so the drakes would have a place to lurk.\"\n—Kasharri, skyknight"
        imageUri = "https://cards.scryfall.io/normal/front/1/1/111ddb99-08a4-4349-a246-d19de32527e2.jpg"
    }
}
