package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource

val MuseVortex = card("Muse Vortex") {
    manaCost = "{X}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Exile the top X cards of your library. You may cast an instant or sorcery spell with mana value X " +
        "or less from among them without paying its mana cost. Then put the exiled instant and sorcery " +
        "cards that weren't cast this way into your hand and the rest on the bottom of your library in a " +
        "random order."

    spell {
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(DynamicAmounts.xValue()))
            exile(top)
            castOneForFree(top, GameObjectFilter.InstantOrSorcery.manaValueAtMostX())
            val remaining = filter(top, GameObjectFilter.Any.currentlyIn(Zone.EXILE))
            val (spells, rest) = filterSplit(remaining, GameObjectFilter.InstantOrSorcery)
            toHand(spells)
            toLibraryBottom(rest, order = CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Kieran Yanner"
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c11b6560-51e8-42d2-a51d-fca70a5807b5.jpg?1783927603"
        ruling("2021-04-16", "If you cast a spell with {X} in its cost without paying its mana cost, you must choose 0 as the value of X.")
        ruling("2021-04-16", "You don’t have to cast an instant or sorcery spell this way. If you don’t, all exiled instant or sorcery cards will be put into your hand.")
    }
}
