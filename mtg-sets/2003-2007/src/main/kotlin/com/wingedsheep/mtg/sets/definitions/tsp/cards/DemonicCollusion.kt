package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect

/**
 * Demonic Collusion — Time Spiral #103 (canonical printing)
 * {3}{B}{B} · Sorcery
 *
 * Buyback—Discard two cards.
 * Search your library for a card, put that card into your hand, then shuffle.
 *
 * The search is for "a card" with no stated quality, so the player must find one (CR 701.23d);
 * the found card is not revealed. That is why this picks exactly one rather than using
 * `Patterns.Library.searchLibrary`, whose pick can fail to find.
 */
val DemonicCollusion = card("Demonic Collusion") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Buyback—Discard two cards. (You may discard two cards in addition to any other costs as you cast this spell. If you do, put this card into your hand as it resolves.)\n" +
        "Search your library for a card, put that card into your hand, then shuffle."

    keywordAbility(KeywordAbility.buyback(Costs.additional.DiscardCards(2)))

    spell {
        effect = Effects.Pipeline {
            val library = gather(CardSource.FromZone(Zone.LIBRARY), search = true)
            val found = chooseExactly(
                1,
                from = library,
                prompt = "Search your library for a card to put into your hand",
                selectedLabel = "Put into your hand"
            )
            toHand(found)
            run(Effects.ShuffleLibrary())
            run(EmitLibrarySearchedEventEffect)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "103"
        artist = "Jim Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/f/1/f1a68a28-05fa-4c6e-896d-ddb9aea3a38d.jpg?1783943234"
    }
}
