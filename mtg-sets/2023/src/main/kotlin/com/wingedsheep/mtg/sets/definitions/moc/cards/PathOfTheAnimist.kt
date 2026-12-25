package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val PathOfTheAnimist = card("Path of the Animist") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Search your library for up to two basic land cards, put them onto the battlefield tapped, then " +
        "shuffle.\n" +
        "Will of the Planeswalkers — Starting with you, each player votes for planeswalk or chaos. If " +
        "planeswalk gets more votes, planeswalk. If chaos gets more votes or the vote is tied, chaos ensues."

    spell {
        effect = Patterns.Library.searchLibrary(
            GameObjectFilter.BasicLand, count = 2, destination = SearchDestination.BATTLEFIELD, entersTapped = true
        ) then
            // The vote happens even without a planar deck.
            Effects.Vote(listOf("Planeswalk", "Chaos"))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Liiga Smilshkalne"
        imageUri = "https://cards.scryfall.io/normal/front/d/a/daf5fe01-6f27-4a78-bff0-0bfbb1bbd49f.jpg?1783917277"
    }
}
