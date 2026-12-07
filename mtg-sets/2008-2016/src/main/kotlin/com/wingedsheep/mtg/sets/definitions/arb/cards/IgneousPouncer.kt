package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Igneous Pouncer
 * {4}{B}{R}
 * Creature — Elemental
 * 5/1
 * Haste
 * Swampcycling {2}, mountaincycling {2}
 *
 * Two typecycling abilities: each is its own activated ability from hand.
 */
val IgneousPouncer = card("Igneous Pouncer") {
    manaCost = "{4}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Elemental"
    power = 5
    toughness = 1
    oracleText = "Haste\nSwampcycling {2}, mountaincycling {2} ({2}, Discard this card: Search your " +
        "library for a Swamp or Mountain card, reveal it, put it into your hand, then shuffle.)"

    keywords(Keyword.HASTE)
    keywordAbility(KeywordAbility.typecycling("Swamp", "{2}"))
    keywordAbility(KeywordAbility.typecycling("Mountain", "{2}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "40"
        artist = "Chippy"
        imageUri = "https://cards.scryfall.io/normal/front/8/3/83d59b32-d47f-4b05-87eb-58ffb8006fa8.jpg?1783942434"
    }
}
