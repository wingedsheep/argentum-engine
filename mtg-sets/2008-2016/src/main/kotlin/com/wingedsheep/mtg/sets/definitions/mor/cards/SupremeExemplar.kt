package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.champion
import com.wingedsheep.sdk.model.Rarity

/**
 * Supreme Exemplar
 * {6}{U}
 * Creature — Elemental
 * 10/10
 *
 * Flying
 * Champion an Elemental
 */
val SupremeExemplar = card("Supreme Exemplar") {
    manaCost = "{6}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Elemental"
    power = 10
    toughness = 10
    oracleText = "Flying\n" +
        "Champion an Elemental (When this enters, sacrifice it unless you exile another Elemental " +
        "you control. When this leaves the battlefield, that card returns to the battlefield.)"

    keywords(Keyword.FLYING)
    champion(Subtype.ELEMENTAL)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "53"
        artist = "Mark Tedin"
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2bea92ba-d6e3-4fba-be81-86b10852a9d1.jpg?1783942795"
    }
}
