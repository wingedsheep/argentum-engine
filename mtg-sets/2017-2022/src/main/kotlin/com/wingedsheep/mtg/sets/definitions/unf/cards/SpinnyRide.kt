package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.AttractionFace
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SpinnyRide = card("Spinny Ride") {
    colorIdentity = ""
    typeLine = "Artifact — Attraction"
    oracleText = "Visit — Tap target creature an opponent controls."

    triggeredAbility {
        trigger = Triggers.you.visitsThisAttraction()
        effect = Effects.Tap(target(TargetFilter.CreatureOpponentControls))
    }

    metadata {
        attractionFaces = mapOf(
            "227a" to AttractionFace(setOf(2, 3, 6), "https://cards.scryfall.io/normal/front/6/1/61ceb59c-fdd7-43f8-8824-fff5e0154271.jpg?1783920483"),
            "227b" to AttractionFace(setOf(2, 4, 6), "https://cards.scryfall.io/normal/front/0/8/0810dc84-dd78-4f49-bc75-92887fd7f653.jpg?1783920482"),
            "227c" to AttractionFace(setOf(2, 5, 6), "https://cards.scryfall.io/normal/front/0/6/06396eac-94d2-4f25-a9b0-7c90cbc0f79d.jpg?1783920482"),
            "227d" to AttractionFace(setOf(3, 4, 6), "https://cards.scryfall.io/normal/front/1/1/113f0bac-098f-4d88-9b8e-82d12ad25dfa.jpg?1783920482"),
            "227e" to AttractionFace(setOf(3, 5, 6), "https://cards.scryfall.io/normal/front/7/8/78ecd2b9-4a23-44fa-93e2-210225d3da47.jpg?1783920481"),
            "227f" to AttractionFace(setOf(4, 5, 6), "https://cards.scryfall.io/normal/front/8/3/83f6b339-06cf-4608-8f66-25c20bdc1230.jpg?1783920481"),
        )
        rarity = Rarity.COMMON
        collectorNumber = "227a"
        artist = "Aaron J. Riley"
        flavorText = "\"The ship spinning out of control was spot-on, but no one shouting, 'Nebula! You fell asleep again!' or openly weeping? Too unrealistic.\"\n—Captain Rex Nebula"
        imageUri = "https://cards.scryfall.io/normal/front/6/1/61ceb59c-fdd7-43f8-8824-fff5e0154271.jpg?1783920483"
    }
}
