package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Merfolk Mesmerist
 * {1}{U}
 * Creature — Merfolk Wizard
 * 1 / 2
 *
 * {U}, {T}: Target player mills two cards.
 */
val MerfolkMesmerist = card("Merfolk Mesmerist") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Wizard"
    oracleText = "{U}, {T}: Target player mills two cards."
    power = 1
    toughness = 2

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Tap)
        val player = target(Targets.Player)
        effect = Patterns.Library.mill(2, player)
        description = "{U}, {T}: Target player mills two cards."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "66"
        artist = "Jana Schirmer & Johannes Voss"
        flavorText = "\"Don't you think if I saw a half-woman, half-fish with three glowing eyes, I'd have remembered?\"\n—Drugo, town guard"
        imageUri = "https://cards.scryfall.io/normal/front/2/2/220dede5-472c-4a09-bdf0-73e722d9d4d2.jpg"
    }
}
