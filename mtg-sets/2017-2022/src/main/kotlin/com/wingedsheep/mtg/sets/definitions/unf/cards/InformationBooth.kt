package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.AttractionFace
import com.wingedsheep.sdk.model.Rarity

val InformationBooth = card("Information Booth") {
    colorIdentity = ""
    typeLine = "Artifact — Attraction"
    oracleText = "Visit — Draw a card."

    triggeredAbility {
        trigger = Triggers.you.visitsThisAttraction()
        effect = Effects.DrawCards(1)
    }

    metadata {
        attractionFaces = mapOf(
            "218a" to AttractionFace(setOf(2, 6), "https://cards.scryfall.io/normal/front/0/1/015dc10f-d1cb-41ed-a32e-3382540109b0.jpg?1783920499"),
            "218b" to AttractionFace(setOf(3, 6), "https://cards.scryfall.io/normal/front/d/c/dcb7aed1-99e8-494c-9bc5-c483d0577f91.jpg?1783920497"),
            "218c" to AttractionFace(setOf(4, 6), "https://cards.scryfall.io/normal/front/1/d/1d9591b2-7cbc-48e4-82c7-103ca6cef37d.jpg?1783920497"),
            "218d" to AttractionFace(setOf(5, 6), "https://cards.scryfall.io/normal/front/6/4/64218e2c-0e5b-48f1-8eea-698c20fbb017.jpg?1783920497"),
        )
        rarity = Rarity.UNCOMMON
        collectorNumber = "218a"
        artist = "Gaboleps"
        flavorText = "\"Sir, this may be the information booth, but I cannot answer ontological questions. It would be arrogant to assume I could describe the true nature of reality. Also there's a line.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/1/015dc10f-d1cb-41ed-a32e-3382540109b0.jpg?1783920499"
    }
}
