package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Citanul Flute — Urza's Saga #289
 * {5} · Artifact
 *
 * {X}, {T}: Search your library for a creature card with mana value X or less, reveal it, put it
 * into your hand, then shuffle.
 *
 * X is bound on activation, and [GameObjectFilter.manaValueAtMostX] reads it off the resolution
 * context while filtering the library (as on Taj-Nar Swordsmith).
 */
val CitanulFlute = card("Citanul Flute") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{X}, {T}: Search your library for a creature card with mana value X or less, " +
        "reveal it, put it into your hand, then shuffle."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap)
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Creature.manaValueAtMostX(),
            reveal = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "289"
        artist = "Berry"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bf71fab2-d936-40f0-bda2-b0630948e1fa.jpg?1783946308"
    }
}
