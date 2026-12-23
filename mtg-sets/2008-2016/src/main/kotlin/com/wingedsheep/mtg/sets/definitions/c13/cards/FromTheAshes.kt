package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.references.Player

val FromTheAshes = card("From the Ashes") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Destroy all nonbasic lands. For each land destroyed this way, its controller may search their " +
        "library for a basic land card and put it onto the battlefield. Then each player who searched " +
        "their library this way shuffles."

    spell {
        effect = Effects.Pipeline {
            val lands = collectFrom(Player.ActivePlayerFirst) {
                gather(GameObjectFilter.NonbasicLand, player = Player.You)
            }
            val destroyed = moveTracked(lands, CardDestination.ToZone(Zone.GRAVEYARD), moveType = MoveType.Destroy)
            // Each destroyed land offers a separate search to its last controller, including
            // searches that find nothing. Only after all the searches does each searcher shuffle.
            val searchers = forEachInCollectionAccumulating(destroyed) {
                collectFrom(Player.ControllerOfIterationEntity) {
                    runCollecting({ Effects.May(it, prompt = "Search your library for a basic land card?") }) {
                        run(
                            Patterns.Library.searchLibrary(
                                filter = GameObjectFilter.BasicLand,
                                destination = SearchDestination.BATTLEFIELD,
                                shuffleAfter = false,
                            )
                        )
                        storePlayer()
                    }
                }
            }
            forEachPlayer(searchers.asPlayers) { run(Effects.ShuffleLibrary()) }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "108"
        artist = "Karl Kopinski"
        imageUri = "https://cards.scryfall.io/normal/front/4/5/4529a3d2-e4e6-4cca-bcea-16b51f69bbec.jpg?1783939669"
    }
}
