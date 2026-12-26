package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Decompose = card("Decompose") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Exile up to three target cards from a single graveyard."

    spell {
        targets(TargetFilter.CardInGraveyard, count = 3, optional = true, sameOwner = true)
        effect = Effects.Pipeline {
            exile(gather(CardSource.ChosenTargets))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "128"
        artist = "Tony Szczudlo"
        flavorText = "\"Sheesh! How am I supposed to make a decent living around here?\"\n—Cabal grave robber"
        imageUri = "https://cards.scryfall.io/normal/front/9/1/916fb8a8-f402-4ef6-8a6b-8fc591e04367.jpg?1783945248"
    }
}
