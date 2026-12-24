package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.references.Player

val TraverseTheOutlands = card("Traverse the Outlands") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Search your library for up to X basic land cards, where X is the greatest power among creatures " +
        "you control. Put those cards onto the battlefield tapped, then shuffle."

    spell {
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.BasicLand,
            count = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).maxPower(),
            destination = SearchDestination.BATTLEFIELD,
            entersTapped = true,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "34"
        artist = "Daarken"
        flavorText = "With such great footsteps, everything is within walking distance."
        imageUri = "https://cards.scryfall.io/normal/front/5/0/507590c4-fe55-404a-926b-24de387a2098.jpg?1783935938"
    }
}
