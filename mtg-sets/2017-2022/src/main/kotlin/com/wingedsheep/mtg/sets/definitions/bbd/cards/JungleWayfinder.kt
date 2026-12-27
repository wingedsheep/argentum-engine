package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.references.Player

val JungleWayfinder = card("Jungle Wayfinder") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Warrior"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, each player may search their library for a basic land card, reveal it, put it into their hand, then shuffle."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            // In turn order, finish every search before any player shuffles.
            val searchers = collectFrom(Player.ActivePlayerFirst) {
                runCollecting({ search ->
                    Effects.May(search, prompt = "Search your library for a basic land card?")
                }) {
                    run(Patterns.Library.searchLibrary(
                        filter = GameObjectFilter.BasicLand,
                        reveal = true,
                        destination = SearchDestination.HAND,
                        shuffleAfter = false
                    ))
                    storePlayer()
                }
            }
            forEachPlayer(searchers.asPlayers) { run(Effects.ShuffleLibrary()) }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "72"
        artist = "Chris Seaman"
        flavorText = "She is adept at navigating the stadium's ever-changing landscape."
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b9f143f7-77e8-43c3-9da6-0d71d446a349.jpg?1783934853"
    }
}
