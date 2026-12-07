package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Burning Inquiry
 * {R}
 * Sorcery
 * Each player draws three cards, then discards three cards at random.
 *
 * Every player draws first (active player, then turn order), and only then does each player discard
 * three cards at random — two passes, not one draw-then-discard per player.
 */
val BurningInquiry = card("Burning Inquiry") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Each player draws three cards, then discards three cards at random."

    spell {
        effect = Effects.ForEachPlayer(Player.Each, Effects.DrawCards(3)) then
            Effects.ForEachPlayer(Player.Each, Patterns.Hand.discardRandom(3))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "128"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "Jariad burned the midnight oil, burned through scroll after scroll, and then burned down his laboratory."
        imageUri = "https://cards.scryfall.io/normal/front/a/4/a448bc9e-f5db-4507-ac40-7d8ee3598585.jpg?1783942375"
        ruling("2009-10-01", "First the player whose turn it is draws three cards, then each other player in turn order does so. Then the active player randomly chooses the three cards they will discard, then each other player in turn order does so. Then all the cards are discarded at the same time.")
        ruling("2009-10-01", "Each player must discard three cards, even a player that (for some reason) didn't actually draw three cards.")
    }
}
