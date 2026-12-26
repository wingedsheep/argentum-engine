package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Insist — Torment #127
 * {G} · Sorcery
 *
 * The next creature spell you cast this turn can't be countered.
 * Draw a card.
 */
val Insist = card("Insist") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "The next creature spell you cast this turn can't be countered.\nDraw a card."

    spell {
        effect = Effects.MakeNextSpellUncounterable(GameObjectFilter.Creature) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "127"
        artist = "Franz Vohwinkel"
        imageUri = "https://cards.scryfall.io/normal/front/4/8/48e1f72d-ef5e-4cea-a0ee-645570a36104.jpg?1783945142"
    }
}
