package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearth
import com.wingedsheep.sdk.model.Rarity

/**
 * Etherium Abomination
 * {3}{U}{B}
 * Artifact Creature — Horror
 * 4/3
 * Unearth {1}{U}{B}
 */
val EtheriumAbomination = card("Etherium Abomination") {
    manaCost = "{3}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Artifact Creature — Horror"
    power = 4
    toughness = 3
    oracleText = "Unearth {1}{U}{B} ({1}{U}{B}: Return this card from your graveyard to the battlefield. It gains " +
        "haste. Exile it at the beginning of the next end step or if it would leave the battlefield. " +
        "Unearth only as a sorcery.)"

    unearth("{1}{U}{B}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "20"
        artist = "Mitch Cotie"
        flavorText = "It was given life by the etherium of a hundred slain Esperites."
        imageUri = "https://cards.scryfall.io/normal/front/3/1/312bbd63-d6ff-4da5-868f-ed68cbc12d43.jpg"
    }
}
