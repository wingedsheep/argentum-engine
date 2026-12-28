package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.AttractionFace
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val RollerCoaster = card("Roller Coaster") {
    colorIdentity = ""
    typeLine = "Artifact — Attraction"
    oracleText = "Visit — Creatures you control get +2/+0 until end of turn."

    triggeredAbility {
        trigger = Triggers.you.visitsThisAttraction()
        effect = Patterns.Group.modifyStatsForAll(2, 0, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        attractionFaces = mapOf(
            "225a" to AttractionFace(setOf(2, 6), "https://cards.scryfall.io/normal/front/f/9/f9ff3a7a-d9b7-494f-991d-db1d0ff2de56.jpg?1783920487"),
            "225b" to AttractionFace(setOf(3, 6), "https://cards.scryfall.io/normal/front/5/6/5636b2c4-ca50-4435-807d-13d74bd15d7c.jpg?1783920486"),
            "225c" to AttractionFace(setOf(4, 6), "https://cards.scryfall.io/normal/front/5/e/5ea3a2df-d327-4d0b-b711-53347a9ff0b5.jpg?1783920487"),
            "225d" to AttractionFace(setOf(5, 6), "https://cards.scryfall.io/normal/front/0/a/0a66ff6a-5194-4139-9323-e23b99a42742.jpg?1783920485"),
        )
        rarity = Rarity.UNCOMMON
        collectorNumber = "225a"
        artist = "Gabor Szikszai"
        flavorText = "Every rider leaves The Fluctuator happy—most because they're thrilled to still be alive."
        imageUri = "https://cards.scryfall.io/normal/front/f/9/f9ff3a7a-d9b7-494f-991d-db1d0ff2de56.jpg?1783920487"
    }
}
