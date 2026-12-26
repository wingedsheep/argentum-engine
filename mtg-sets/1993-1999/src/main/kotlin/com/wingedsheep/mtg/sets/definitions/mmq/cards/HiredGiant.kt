package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.references.Player

val HiredGiant = card("Hired Giant") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Giant"
    power = 4
    toughness = 4
    oracleText = "When this creature enters, each other player may search their library for a land card and put " +
        "that card onto the battlefield. Then each player who searched their library this way shuffles."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val searched = collectFrom(Player.EachOtherPlayer) {
                runStoringCollection { key ->
                    Effects.May(
                        Patterns.Library.searchLibrary(
                            filter = GameObjectFilter.Land,
                            destination = SearchDestination.BATTLEFIELD,
                            shuffleAfter = false
                        ) then Effects.StorePlayerIn(key),
                        prompt = "Search your library for a land card to put onto the battlefield?"
                    )
                }
            }
            run(Effects.ForEachPlayer(searched.asPlayers, Effects.ShuffleLibrary()))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "194"
        artist = "Ben Thompson"
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dc33920a-f05c-46fa-b94b-278af0022b78.jpg?1783945938"
    }
}
