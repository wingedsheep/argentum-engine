package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.AttractionFace
import com.wingedsheep.sdk.model.Rarity

val CostumeShop = card("Costume Shop") {
    colorIdentity = ""
    typeLine = "Artifact — Attraction"
    oracleText = "Visit — You may put a sticker on a nonland permanent you own."

    triggeredAbility {
        trigger = Triggers.you.visitsThisAttraction()
        effect = Effects.PutSticker()
    }

    metadata {
        attractionFaces = mapOf(
            "206a" to AttractionFace(setOf(2, 3, 6), "https://cards.scryfall.io/normal/front/c/8/c81dd9df-0eeb-42fd-8dd0-fd7f154954e0.jpg?1783920517"),
            "206b" to AttractionFace(setOf(2, 4, 6), "https://cards.scryfall.io/normal/front/8/0/80f89ff2-6da0-40ea-998c-cb6893c5d0fa.jpg?1783920517"),
            "206c" to AttractionFace(setOf(2, 5, 6), "https://cards.scryfall.io/normal/front/8/f/8f9e5578-266c-45d2-86b8-0ff32fa9f80a.jpg?1783920516"),
            "206d" to AttractionFace(setOf(3, 4, 6), "https://cards.scryfall.io/normal/front/0/6/0610d3b7-1066-4dbf-af12-55e2d9a984b5.jpg?1783920517"),
            "206e" to AttractionFace(setOf(3, 5, 6), "https://cards.scryfall.io/normal/front/1/c/1cd3e471-c342-4590-ac8e-1064ba2c6beb.jpg?1783920514"),
            "206f" to AttractionFace(setOf(4, 5, 6), "https://cards.scryfall.io/normal/front/6/4/64539d25-b2af-4a12-b8ee-03d24a91b07e.jpg?1783920515"),
        )
        rarity = Rarity.COMMON
        collectorNumber = "206a"
        artist = "Raluca Marinescu"
        flavorText = "Outfits you'll love at prices you'll tolerate."
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c81dd9df-0eeb-42fd-8dd0-fd7f154954e0.jpg?1783920517"
    }
}
