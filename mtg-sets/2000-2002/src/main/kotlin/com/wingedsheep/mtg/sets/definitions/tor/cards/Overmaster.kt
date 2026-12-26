package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Overmaster — Torment #104
 * {R} · Sorcery
 *
 * The next instant or sorcery spell you cast this turn can't be countered.
 * Draw a card.
 *
 * Only the first instant or sorcery spell cast after this resolves is protected. Other spells cast
 * before it don't use the effect up.
 */
val Overmaster = card("Overmaster") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "The next instant or sorcery spell you cast this turn can't be countered.\nDraw a card."

    spell {
        effect = Effects.MakeNextSpellUncounterable(GameObjectFilter.InstantOrSorcery) then
            Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "104"
        artist = "Anthony S. Waters"
        imageUri = "https://cards.scryfall.io/normal/front/a/f/afd2e0f0-8a8e-4021-bd24-aff1a3212345.jpg?1783945147"
    }
}
