package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.references.Player

val CollectiveVoyage = card("Collective Voyage") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Join forces — Starting with you, each player may pay any amount of mana. Each player searches " +
        "their library for up to X basic land cards, where X is the total amount of mana paid this way, " +
        "puts them onto the battlefield tapped, then shuffles."

    spell {
        effect = Patterns.Mechanic.joinForces { total ->
            forEachPlayer(Player.ActivePlayerFirst) {
                run(Patterns.Library.searchLibrary(
                    filter = GameObjectFilter.BasicLand,
                    count = total,
                    destination = SearchDestination.BATTLEFIELD,
                    entersTapped = true
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "147"
        artist = "Charles Urbach"
        imageUri = "https://cards.scryfall.io/normal/front/6/1/61f23264-cd1c-45b6-8f7e-f8c827b0820d.jpg?1783941199"
        ruling("2011-09-22", "You may find any number of basic lands up to X, including zero. However, searching and shuffling your library is not optional.")
    }
}
