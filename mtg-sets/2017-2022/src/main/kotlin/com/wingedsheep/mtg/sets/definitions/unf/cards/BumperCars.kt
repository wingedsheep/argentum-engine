package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.AttractionFace
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BumperCars = card("Bumper Cars") {
    colorIdentity = ""
    typeLine = "Artifact — Attraction"
    oracleText = "Visit — Target creature must be blocked this turn if able."

    triggeredAbility {
        trigger = Triggers.you.visitsThisAttraction()
        effect = Effects.MustBeBlocked(target(TargetFilter.Creature), allCreatures = false)
    }

    metadata {
        attractionFaces = mapOf(
            "202a" to AttractionFace(setOf(2, 3, 6), "https://cards.scryfall.io/normal/front/2/b/2bdefffa-14bb-4a2b-9e75-13e29eaa6677.jpg?1783920523"),
            "202b" to AttractionFace(setOf(2, 4, 6), "https://cards.scryfall.io/normal/front/1/e/1e52d857-b673-427a-84b7-fd8a65650aec.jpg?1783920523"),
            "202c" to AttractionFace(setOf(2, 5, 6), "https://cards.scryfall.io/normal/front/9/1/91ccdc1b-ad12-4d2d-bb9e-0b0d50b9a644.jpg?1783920523"),
            "202d" to AttractionFace(setOf(3, 4, 6), "https://cards.scryfall.io/normal/front/7/2/7254a788-ea08-4daa-b8db-c8f0c3c84a2e.jpg?1783920523"),
            "202e" to AttractionFace(setOf(3, 5, 6), "https://cards.scryfall.io/normal/front/5/6/56fa2347-5967-4736-ad11-d8299a331907.jpg?1783920521"),
            "202f" to AttractionFace(setOf(4, 5, 6), "https://cards.scryfall.io/normal/front/1/b/1bb790c6-8195-488c-b64d-83faf8699304.jpg?1783920520"),
        )
        rarity = Rarity.UNCOMMON
        collectorNumber = "202a"
        artist = "Gabor Szikszai"
        flavorText = "\"These bumping cars remind me of the time your amusement park smashed into my planet.\"\n—Ambassador Blorpityblorpboop"
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2bdefffa-14bb-4a2b-9e75-13e29eaa6677.jpg?1783920523"
        ruling("2022-10-07", "During the declare blockers step, the defending player must assign at least one blocker to each creature that must be blocked if that player controls any creatures that could block it.")
        ruling("2022-10-07", "If multiple attacking creatures must be blocked, the defending player must assign blockers in such a way that the greatest number of those attacking creatures are blocked.")
    }
}
