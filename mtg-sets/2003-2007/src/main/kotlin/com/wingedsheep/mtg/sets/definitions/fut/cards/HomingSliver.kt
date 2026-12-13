package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantCyclingToCardsInHand
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Homing Sliver
 * {2}{R}
 * Creature — Sliver
 * 2/2
 *
 * Each Sliver card in each player's hand has slivercycling {3}.
 * Slivercycling {3} ({3}, Discard this card: Search your library for a Sliver card, reveal it, put it
 * into your hand, then shuffle.)
 *
 * The static ability works only from the battlefield; the printed slivercycling is what lets Homing
 * Sliver itself cycle from a hand with no other one in play.
 */
val HomingSliver = card("Homing Sliver") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Sliver"
    power = 2
    toughness = 2
    oracleText = "Each Sliver card in each player's hand has slivercycling {3}.\n" +
        "Slivercycling {3} ({3}, Discard this card: Search your library for a Sliver card, reveal it, put it into your hand, then shuffle.)"

    staticAbility {
        ability = GrantCyclingToCardsInHand(
            filter = GameObjectFilter.Any.withSubtype("Sliver"),
            cycling = KeywordAbility.typecycling("Sliver", "{3}"),
            players = Player.Each,
        )
    }

    keywordAbility(KeywordAbility.typecycling("Sliver", "{3}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "118"
        artist = "Trevor Hairsine"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0c876479-5040-4d36-b43a-54d7fc9160c1.jpg?1783943101"
    }
}
