package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val BorderlandExplorer = card("Borderland Explorer") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Scout"
    power = 3
    toughness = 1
    oracleText = "When this creature enters, each player may discard a card. Each player who discarded a card this " +
        "way may search their library for a basic land card, reveal it, put it into their hand, then shuffle."

    triggeredAbility {
        trigger = Triggers.self.enters()
        // Everyone decides in turn order, then all discard at once; the lands are revealed together too.
        effect = Effects.Pipeline {
            val (cards, discarders) = forEachPlayerCollecting(Player.ActivePlayerFirst) {
                val card = chooseUpTo(1, gather(Zone.HAND), prompt = "Discard a card to search for a basic land card?")
                listOf(card, storePlayer(onlyIf = Conditions.CollectionContainsMatch(card)))
            }
            discard(cards)
            val searchers = collectFrom(discarders.asPlayers) {
                runCollecting({ Effects.May(it, prompt = "Search your library for a basic land card?") }) { storePlayer() }
            }
            val found = collectFrom(searchers.asPlayers) {
                chooseUpTo(
                    1, gather(CardSource.FromZone(Zone.LIBRARY, Player.You), search = true),
                    filter = GameObjectFilter.BasicLand, prompt = "Search your library for a basic land card",
                )
            }
            reveal(found)
            toHand(found)
            run(Effects.ForEachPlayer(searchers.asPlayers, Effects.ShuffleLibrary() then Effects.EmitLibrarySearched()))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "61"
        artist = "Lucas Graciano"
        imageUri = "https://cards.scryfall.io/normal/front/d/e/dec6181f-c8bc-4858-912a-181b423185cd.jpg?1783937345"
        ruling("2016-08-23", "Players decide whether or not they’re discarding a card in turn order. Each player will know if previous players are discarding, but not what they are discarding. All cards to be discarded are set aside, then revealed and discarded simultaneously. Similarly, all basic land cards searched for are set aside, then revealed simultaneously.")
    }
}
