package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.references.Player

val VeteranExplorer = card("Veteran Explorer") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Soldier Scout"
    power = 1
    toughness = 1
    oracleText = "When this creature dies, each player may search their library for up to two basic land cards, put " +
        "them onto the battlefield, then shuffle."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.Pipeline {
            // In turn order, finish every search before any player shuffles.
            val searchers = collectFrom(Player.ActivePlayerFirst) {
                runCollecting({ search ->
                    Effects.May(search, prompt = "Search your library for up to two basic lands?")
                }) {
                    run(Patterns.Library.searchLibrary(
                        filter = GameObjectFilter.BasicLand,
                        count = 2,
                        destination = SearchDestination.BATTLEFIELD,
                        shuffleAfter = false
                    ))
                    storePlayer()
                }
            }
            forEachPlayer(searchers.asPlayers) { run(Effects.ShuffleLibrary()) }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "144"
        artist = "David A. Cherry"
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bdac36f2-99ce-4d48-90fa-aa7439778ffc.jpg?1783946716"
        ruling("2008-04-01", "The player whose turn it is searches their library (or chooses not to), then each other player in turn order does the same. Then the player whose turn it is shuffles their library (if that player searched), then each other player in turn order does the same.")
    }
}
