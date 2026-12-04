package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedIfDefenderControls
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Scrapdiver Serpent — Scars of Mirrodin #41
 * {5}{U}{U} · Creature — Serpent · 5/5
 *
 * This creature can't be blocked as long as defending player controls an artifact.
 *
 * "Artifactwalk", the same shape as Neurok Spy: [CantBeBlockedIfDefenderControls] over the unscoped
 * artifact filter checks the *defending* player's battlefield, not any opponent's.
 */
val ScrapdiverSerpent = card("Scrapdiver Serpent") {
    manaCost = "{5}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Serpent"
    power = 5
    toughness = 5
    oracleText = "This creature can't be blocked as long as defending player controls an artifact."

    staticAbility {
        ability = CantBeBlockedIfDefenderControls(GameObjectFilter.Artifact)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "41"
        artist = "Adrian Smith"
        flavorText = "Smart artificers clean up after themselves."
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8c6b5db0-7d2c-4337-b1c4-9e1219f603c7.jpg?1783941738"
    }
}
