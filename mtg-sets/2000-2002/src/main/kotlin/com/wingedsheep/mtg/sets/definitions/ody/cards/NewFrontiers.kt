package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player

val NewFrontiers = card("New Frontiers") {
    manaCost = "{X}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Each player may search their library for up to X basic land cards and put them onto the " +
        "battlefield tapped. Then each player who searched their library this way shuffles."

    spell {
        effect = Effects.Pipeline {
            // Even a player who finds no lands shuffles if they opted to search.
            val searchers = collectFrom(Player.ActivePlayerFirst) {
                runCollecting({ Effects.May(it, prompt = "Search your library for up to X basic land cards?") }) {
                    storePlayer()
                }
            }
            val lands = collectFrom(searchers.asPlayers) {
                val available = gather(
                    CardSource.FromZone(Zone.LIBRARY, Player.You, GameObjectFilter.BasicLand),
                    search = true
                )
                val chosen = chooseUpTo(
                    DynamicAmounts.xValue(), available,
                    prompt = "Choose basic land cards to put onto the battlefield tapped"
                )
                run(Effects.EmitLibrarySearched())
                chosen
            }
            move(
                lands, CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.Tapped),
                underOwnersControl = true
            )
            forEachPlayer(searchers.asPlayers) { run(Effects.ShuffleLibrary()) }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "257"
        artist = "Ron Spencer"
        flavorText = "Spreading a blanket of growth to warm a weary world."
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fd1f6cfa-9576-4bb8-83db-33c2b147206d.jpg?1783945213"
    }
}
