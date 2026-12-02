package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Myr Superion
 * {2}
 * Artifact Creature — Myr
 * 5/6
 *
 * Spend only mana produced by creatures to cast this spell.
 */
val MyrSuperion = card("Myr Superion") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Myr"
    oracleText = "Spend only mana produced by creatures to cast this spell."
    power = 5
    toughness = 6

    castManaSources = GameObjectFilter.Creature

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "146"
        artist = "Jana Schirmer & Johannes Voss"
        flavorText = "Two kinds of myr survive: the powerful and those that stay close by them."
        imageUri = "https://cards.scryfall.io/normal/front/2/9/290c6036-02a3-43fa-b0d4-af3818794c3c.jpg?1783941293"
    }
}
