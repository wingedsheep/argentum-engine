package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.AttractionFace
import com.wingedsheep.sdk.model.Rarity

val ConcessionStand = card("Concession Stand") {
    colorIdentity = ""
    typeLine = "Artifact — Attraction"
    oracleText = "Visit — Create a Food token. (It's an artifact with \"{2}, {T}, Sacrifice this artifact: You gain 3 life.\")"

    triggeredAbility {
        trigger = Triggers.you.visitsThisAttraction()
        effect = Effects.CreateFood()
    }

    metadata {
        attractionFaces = mapOf(
            "205a" to AttractionFace(setOf(2, 6), "https://cards.scryfall.io/normal/front/4/9/49ab8948-1080-487b-b0a0-c5d11935141f.jpg?1783920519"),
            "205b" to AttractionFace(setOf(3, 6), "https://cards.scryfall.io/normal/front/4/4/443739b2-22da-4ac8-907e-71a3b6c49a3f.jpg?1783920518"),
            "205c" to AttractionFace(setOf(4, 6), "https://cards.scryfall.io/normal/front/c/6/c6289bc9-e77f-4764-bae8-96d4569ac737.jpg?1783920518"),
            "205d" to AttractionFace(setOf(5, 6), "https://cards.scryfall.io/normal/front/5/1/514e6039-2722-4350-a8e0-b2964d6c100d.jpg?1783920518"),
        )
        rarity = Rarity.UNCOMMON
        collectorNumber = "205a"
        artist = "David Sladek"
        flavorText = "Eating here is always a concession."
        imageUri = "https://cards.scryfall.io/normal/front/4/9/49ab8948-1080-487b-b0a0-c5d11935141f.jpg?1783920519"
    }
}
