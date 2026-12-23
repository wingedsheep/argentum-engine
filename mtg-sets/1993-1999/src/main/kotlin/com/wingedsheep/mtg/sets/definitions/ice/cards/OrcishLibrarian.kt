package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

val OrcishLibrarian = card("Orcish Librarian") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Orc"
    power = 1
    toughness = 1
    oracleText = "{R}, {T}: Look at the top eight cards of your library. Exile four of them at random, then put the " +
        "rest on top of your library in any order."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.Tap)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(8))
            val (removed, kept) = chooseRandomSplit(4, top)
            exile(removed)
            toLibraryTop(kept)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "209"
        artist = "Phil Foglio"
        flavorText = "Us hungry, need food . . . . Lots of books . . . . Hmm . . . ."
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8ed908d6-6d06-4ccb-9577-37ef2d01c1a5.jpg?1783947484"
        ruling("2004-10-04", "You do get to look at the remaining 4 cards before deciding which order to put them back in.")
    }
}
