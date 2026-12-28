package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.AttractionFace
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val KiddieCoaster = card("Kiddie Coaster") {
    colorIdentity = ""
    typeLine = "Artifact — Attraction"
    oracleText = "Visit — Creatures you control get +1/+0 until end of turn."

    triggeredAbility {
        trigger = Triggers.you.visitsThisAttraction()
        effect = Patterns.Group.modifyStatsForAll(1, 0, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        attractionFaces = mapOf(
            "219a" to AttractionFace(setOf(2, 3, 6), "https://cards.scryfall.io/normal/front/4/5/451731e1-ac14-426c-a853-d502d10394a0.jpg?1783920497"),
            "219b" to AttractionFace(setOf(2, 4, 6), "https://cards.scryfall.io/normal/front/f/a/fa7df12a-6284-441c-8bc0-abd1c01dca4f.jpg?1783920496"),
            "219c" to AttractionFace(setOf(2, 5, 6), "https://cards.scryfall.io/normal/front/0/0/008d7d1f-8635-41d5-9921-11d8043a6206.jpg?1783920495"),
            "219d" to AttractionFace(setOf(3, 4, 6), "https://cards.scryfall.io/normal/front/c/9/c9f999ad-05df-4c95-bcce-e3d8c0827c3e.jpg?1783920495"),
            "219e" to AttractionFace(setOf(3, 5, 6), "https://cards.scryfall.io/normal/front/b/6/b6edec11-0d16-4228-af1b-92c0cafb8a3a.jpg?1783920495"),
            "219f" to AttractionFace(setOf(4, 5, 6), "https://cards.scryfall.io/normal/front/9/d/9d386c2a-df7e-4839-b81d-99e2b9e364df.jpg?1783920493"),
        )
        rarity = Rarity.COMMON
        collectorNumber = "219a"
        artist = "Marco Bucci"
        flavorText = "The only ride that's never failed a safety inspection."
        imageUri = "https://cards.scryfall.io/normal/front/4/5/451731e1-ac14-426c-a853-d502d10394a0.jpg?1783920497"
    }
}
