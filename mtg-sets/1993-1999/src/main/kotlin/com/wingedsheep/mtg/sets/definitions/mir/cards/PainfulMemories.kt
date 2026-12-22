package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

val PainfulMemories = card("Painful Memories") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Look at target opponent's hand and choose a card from it. Put that card on top of that player's " +
        "library."

    spell {
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, t.asPlayer))
            val chosen = chooseExactly(1, hand, prompt = "Choose a card to put on top of that player's library")
            toLibraryTop(chosen, t.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "133"
        artist = "John Coulthart"
        flavorText = "\"It is terrible how one brief action can live forever in memory.\"\n—Jolrael"
        imageUri = "https://cards.scryfall.io/normal/front/7/9/79223c17-ecb1-47f1-8e24-eea464cc9b1e.jpg?1783947089"
    }
}
