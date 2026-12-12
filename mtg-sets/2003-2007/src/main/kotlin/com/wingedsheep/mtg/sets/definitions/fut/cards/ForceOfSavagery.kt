package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Force of Savagery
 * {2}{G}
 * Creature — Elemental
 * 8/0
 *
 * Trample
 *
 * An 8/0 goes to the graveyard as a state-based action unless something already raises its toughness
 * as it enters; nothing on the card needs to say so.
 */
val ForceOfSavagery = card("Force of Savagery") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elemental"
    power = 8
    toughness = 0
    oracleText = "Trample"

    keywords(Keyword.TRAMPLE)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "126"
        artist = "Dan Murayama Scott"
        flavorText = "\"Life cannot be created and then abandoned. It must be nurtured and fed so that it may express its ripened might.\"\n—Freyalise"
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b344511d-631e-4f1d-9d7d-d7c89a473d1b.jpg"
    }
}
