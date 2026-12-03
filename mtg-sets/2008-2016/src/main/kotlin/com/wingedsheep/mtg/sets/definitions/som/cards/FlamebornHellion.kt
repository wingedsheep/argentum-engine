package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.MustAttack

/**
 * Flameborn Hellion
 * {5}{R}
 * Creature — Hellion
 * 5/4
 * Haste
 * This creature attacks each combat if able.
 */
val FlamebornHellion = card("Flameborn Hellion") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Hellion"
    power = 5
    toughness = 4
    oracleText = "Haste\nThis creature attacks each combat if able."

    keywords(Keyword.HASTE)

    staticAbility {
        ability = MustAttack()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "89"
        artist = "Aleksi Briclot"
        flavorText = "\"The most reliable omen of a future hellion attack is a past hellion attack.\"\n—Spear-Tribe teaching"
        imageUri = "https://cards.scryfall.io/normal/front/8/4/84e0e5f5-b51a-4386-827b-c0eb8c877efb.jpg?1783941725"
    }
}
