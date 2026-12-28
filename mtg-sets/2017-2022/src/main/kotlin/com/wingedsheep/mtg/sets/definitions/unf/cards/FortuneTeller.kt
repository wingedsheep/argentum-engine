package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.AttractionFace
import com.wingedsheep.sdk.model.Rarity

val FortuneTeller = card("Fortune Teller") {
    colorIdentity = ""
    typeLine = "Artifact — Attraction"
    oracleText = "Visit — Scry 1."

    triggeredAbility {
        trigger = Triggers.you.visitsThisAttraction()
        effect = Effects.Scry(1)
    }

    metadata {
        attractionFaces = mapOf(
            "212a" to AttractionFace(setOf(2, 3, 6), "https://cards.scryfall.io/normal/front/f/d/fde28457-2a4d-44e0-9d03-31173d411c34.jpg?1783920506"),
            "212b" to AttractionFace(setOf(2, 4, 6), "https://cards.scryfall.io/normal/front/7/e/7e68a801-fe89-46a7-b097-2ba79214482b.jpg?1783920506"),
            "212c" to AttractionFace(setOf(2, 5, 6), "https://cards.scryfall.io/normal/front/4/7/477eece7-f94f-4988-a5ba-11cab94152d2.jpg?1783920506"),
            "212d" to AttractionFace(setOf(3, 4, 6), "https://cards.scryfall.io/normal/front/7/4/74018663-1f57-44ed-8c98-97bd96e8100d.jpg?1783920504"),
            "212e" to AttractionFace(setOf(3, 5, 6), "https://cards.scryfall.io/normal/front/a/6/a68ac1c8-d802-4854-b2bf-4686efa62a97.jpg?1783920505"),
            "212f" to AttractionFace(setOf(4, 5, 6), "https://cards.scryfall.io/normal/front/5/3/533f3be9-82a1-45a4-bd91-f34eab32ade4.jpg?1783920504"),
        )
        rarity = Rarity.COMMON
        collectorNumber = "212a"
        artist = "Jamroz Gary"
        flavorText = "TODAY'S FORTUNE: YOU WILL REGRET SPENDING YOUR MONEY ON THIS FORTUNE."
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fde28457-2a4d-44e0-9d03-31173d411c34.jpg?1783920506"
    }
}
