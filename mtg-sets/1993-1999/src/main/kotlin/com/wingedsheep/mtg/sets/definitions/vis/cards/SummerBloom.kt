package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity


/**
 * Summer Bloom
 * {1}{G}
 * Sorcery
 * You may play up to three additional lands this turn.
 */
val SummerBloom = card("Summer Bloom") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "You may play up to three additional lands this turn."
    spell {
        effect = Effects.PlayAdditionalLands(3)
    }
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "122"
        artist = "Nicola Leonard"
        flavorText = "\"Our love is like the river in the summer season of long rains. / For a little while it spilled its banks, flooding the crops in the fields.\"\n—\"Love Song of Night and Day\""
        imageUri = "https://cards.scryfall.io/normal/front/3/5/35d78f4e-d95d-49bc-9971-06a68a4e35fd.jpg"
        ruling("2004-10-04", "This spell increases the number of lands you can play in a turn. The land cards are played as you would normally play lands.")
    }
}
