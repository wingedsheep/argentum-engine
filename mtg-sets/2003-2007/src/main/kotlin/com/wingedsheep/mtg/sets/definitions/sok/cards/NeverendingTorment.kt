package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

val NeverendingTorment = card("Neverending Torment") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Search target player's library for X cards, where X is the number of cards in your hand, and exile them. Then that player shuffles.\n" +
        "Epic (For the rest of the game, you can't cast spells. At the beginning of each of your upkeeps, copy this spell except for its epic ability. You may choose a new target for the copy.)"

    keywords(Keyword.EPIC)

    spell {
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            val library = gather(CardSource.FromZone(Zone.LIBRARY, player.asPlayer), search = true)
            val found = chooseExactly(
                DynamicAmounts.cardsInYourHand(),
                from = library,
                prompt = "Choose a card to exile for each card in your hand",
                selectedLabel = "Exile"
            )
            exile(found, player.asPlayer)
            run(Effects.ShuffleLibrary(player))
            run(Effects.EmitLibrarySearched())
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "83"
        artist = "Thomas Gianni"
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3f91f678-9d3a-4502-81a6-3e1676aa447a.jpg?1783944151"
    }
}
