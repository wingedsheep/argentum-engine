package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Jhessian Zombies
 * {4}{U}{B}
 * Creature — Zombie
 * 2/4
 * Fear
 * Islandcycling {2}, swampcycling {2}
 *
 * Two typecycling abilities: each is its own activated ability from hand.
 */
val JhessianZombies = card("Jhessian Zombies") {
    manaCost = "{4}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Creature — Zombie"
    power = 2
    toughness = 4
    oracleText = "Fear (This creature can't be blocked except by artifact creatures and/or black creatures.)\n" +
        "Islandcycling {2}, swampcycling {2} ({2}, Discard this card: Search your library for an Island " +
        "or Swamp card, reveal it, put it into your hand, then shuffle.)"

    keywords(Keyword.FEAR)
    keywordAbility(KeywordAbility.typecycling("Island", "{2}"))
    keywordAbility(KeywordAbility.typecycling("Swamp", "{2}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "22"
        artist = "Ash Wood"
        imageUri = "https://cards.scryfall.io/normal/front/1/4/14d3f7fd-f414-4c17-ad63-c8b39bde301d.jpg?1783942438"
    }
}
