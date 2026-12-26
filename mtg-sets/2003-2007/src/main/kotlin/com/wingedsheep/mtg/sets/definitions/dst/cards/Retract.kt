package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Retract = card("Retract") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Return all artifacts you control to their owner's hand."

    spell {
        effect = Effects.Pipeline {
            toHand(gather(GameObjectFilter.Artifact.youControl()))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Matt Cavotta"
        flavorText = "\"Secrets are meant to remain secret.\"\n—Memnarch"
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4e09a443-0a00-458a-b351-8cb188e9218c.jpg?1783944447"
    }
}
