package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Conflux — Conflux #102
 * {3}{W}{U}{B}{R}{G} · Sorcery
 *
 * Search your library for a white card, a blue card, a black card, a red card, and a green card.
 * Reveal those cards, put them into your hand, then shuffle.
 *
 * One search (one library-searched event), five "up to one" picks — the Shard Convergence / Gem of
 * Becoming shape. Each pick matches a colour (`Any.withColor`), so a multicoloured card qualifies for
 * any of its colours; each chooses from the previous pick's remainder, so one card fills only one slot,
 * while another card of the same colours can fill a different slot (rulings). Any slot may come up empty.
 */
val Conflux = card("Conflux") {
    manaCost = "{3}{W}{U}{B}{R}{G}"
    colorIdentity = "WUBRG"
    typeLine = "Sorcery"
    oracleText = "Search your library for a white card, a blue card, a black card, a red card, and a green card. " +
        "Reveal those cards, put them into your hand, then shuffle."

    spell {
        effect = Effects.Pipeline {
            val library = gather(CardSource.FromZone(Zone.LIBRARY, Player.You, GameObjectFilter.Any), search = true)
            val white = chooseUpToSplit(
                1, from = library,
                filter = GameObjectFilter.Any.withColor(Color.WHITE),
                prompt = "Search your library for a white card",
                selectedLabel = "Put into your hand"
            )
            val blue = chooseUpToSplit(
                1, from = white.remainder,
                filter = GameObjectFilter.Any.withColor(Color.BLUE),
                prompt = "Search your library for a blue card",
                selectedLabel = "Put into your hand"
            )
            val black = chooseUpToSplit(
                1, from = blue.remainder,
                filter = GameObjectFilter.Any.withColor(Color.BLACK),
                prompt = "Search your library for a black card",
                selectedLabel = "Put into your hand"
            )
            val red = chooseUpToSplit(
                1, from = black.remainder,
                filter = GameObjectFilter.Any.withColor(Color.RED),
                prompt = "Search your library for a red card",
                selectedLabel = "Put into your hand"
            )
            val green = chooseUpTo(
                1, from = red.remainder,
                filter = GameObjectFilter.Any.withColor(Color.GREEN),
                prompt = "Search your library for a green card",
                selectedLabel = "Put into your hand"
            )
            toHand(white.selected, revealed = true)
            toHand(blue.selected, revealed = true)
            toHand(black.selected, revealed = true)
            toHand(red.selected, revealed = true)
            toHand(green, revealed = true)
            run(Effects.ShuffleLibrary())
            run(EmitLibrarySearchedEventEffect)
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "102"
        artist = "Karl Kopinski"
        flavorText = "After years of world-bending machinations, Bolas's triumph is at hand."
        imageUri = "https://cards.scryfall.io/normal/front/d/b/db21da75-8d6a-4c8c-a83b-aab8290b586f.jpg?1783942470"
        ruling("2018-03-16", "You don't have to find all five cards.")
        ruling(
            "2018-03-16",
            "You may find multicolored cards with Conflux. The white card you find, for example, can be any number of colors, as long as white is one of them. What colors it is won't impact what other cards you can find. For example, you may find a white-blue card as the white card and another white-blue card as the blue card."
        )
    }
}
