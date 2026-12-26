package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource

val QuietSpeculation = card("Quiet Speculation") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Search target player's library for up to three cards with flashback and put them into that player's graveyard. Then the player shuffles."

    spell {
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            val cards = gather(
                CardSource.FromZone(Zone.LIBRARY, player.asPlayer),
                search = true,
            )
            val chosen = chooseUpTo(
                3, from = cards,
                filter = GameObjectFilter.Any.withKeyword(Keyword.FLASHBACK),
                showAllCards = true,
                prompt = "Choose up to three cards with flashback to put into that player's graveyard.",
                selectedLabel = "Put into graveyard",
            )
            toGraveyard(chosen, player.asPlayer)
            run(Effects.ShuffleLibrary(player))
            run(Effects.EmitLibrarySearched())
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "49"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/71a314fa-293b-486f-95d8-267d340e4d8e.jpg"
    }
}
