package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.references.Player

val NobleBenefactor = card("Noble Benefactor") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Cleric"
    power = 2
    toughness = 2
    oracleText = "When this creature dies, each player may search their library for a card and put that card into " +
        "their hand. Then each player who searched their library this way shuffles."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.Pipeline {
            // All players finish searching before anyone shuffles. A player who opted in
            // must find a card if able, since the search has no quality restriction.
            val searchers = collectFrom(Player.ActivePlayerFirst) {
                runCollecting({ search ->
                    Effects.May(search, prompt = "Search your library for a card?")
                }) {
                    val library = gather(CardSource.FromZone(Zone.LIBRARY), search = true)
                    toHand(chooseExactly(1, library, prompt = "Choose a card to put into your hand"))
                    run(EmitLibrarySearchedEventEffect)
                    storePlayer()
                }
            }
            forEachPlayer(searchers.asPlayers) { run(Effects.ShuffleLibrary()) }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "44"
        artist = "DiTerlizzi"
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bd221f30-1773-4e05-a40f-022a9306ef89.jpg?1783946741"
        ruling("2008-04-01", "The player whose turn it is searches their library (or chooses not to), then each other player in turn order does the same. Then the player whose turn it is shuffles their library (if that player searched), then each other player in turn order does the same.")
    }
}
