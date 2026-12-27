package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource

val CollectedConjuring = card("Collected Conjuring") {
    manaCost = "{2}{U}{R}"
    colorIdentity = "RU"
    typeLine = "Sorcery"
    oracleText = "Exile the top six cards of your library. You may cast up to two sorcery spells with mana value 3 or less from among them without paying their mana costs. Put the exiled cards not cast this way on the bottom of your library in a random order."

    spell {
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(6))
            exile(top)
            repeat(2) {
                castOneForFree(
                    filter(top, GameObjectFilter.Any.currentlyIn(Zone.EXILE)),
                    GameObjectFilter.Sorcery.manaValueAtMost(3)
                )
            }
            toLibraryBottom(filter(top, GameObjectFilter.Any.currentlyIn(Zone.EXILE)), order = CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "196"
        artist = "Steve Argyle"
        imageUri = "https://cards.scryfall.io/normal/front/b/a/ba1d0ac1-e805-4213-a46e-cf124680d082.jpg?1783933087"
        ruling("2019-06-14", "If a spell has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2019-06-14", "You may cast the two sorcery cards in either order. The second is cast before the first resolves.")
        ruling("2019-06-14", "Each individual spell you cast this way must have mana value 3 or less. Their total mana value could be greater.")
        ruling("2019-06-14", "You must cast any of the exiled cards you wish to cast while Collected Conjuring is resolving. You can’t cast them later in the turn.")
        ruling("2019-06-14", "If you cast a card “without paying its mana cost,” you can’t choose to cast it for any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs (such as that of Tormenting Voice), you must pay those to cast the card.")
    }
}
