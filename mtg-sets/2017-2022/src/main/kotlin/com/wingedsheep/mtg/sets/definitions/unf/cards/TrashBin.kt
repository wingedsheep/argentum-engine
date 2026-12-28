package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.AttractionFace
import com.wingedsheep.sdk.model.Rarity

val TrashBin = card("Trash Bin") {
    colorIdentity = ""
    typeLine = "Artifact — Attraction"
    oracleText = "Visit — Mill two cards, then return a card at random from your graveyard to your hand. (To mill a card, a player puts the top card of their library into their graveyard.)"

    triggeredAbility {
        trigger = Triggers.you.visitsThisAttraction()
        effect = Effects.Pipeline {
            mill(2)
            toHand(chooseRandom(1, from = gather(Zone.GRAVEYARD)))
        }
    }

    metadata {
        attractionFaces = mapOf(
            "232a" to AttractionFace(setOf(2, 6), "https://cards.scryfall.io/normal/front/f/0/f07c39f7-5c3e-40f6-b584-458b65282a7e.jpg?1783920472"),
            "232b" to AttractionFace(setOf(3, 6), "https://cards.scryfall.io/normal/front/6/b/6ba10e7e-f2fc-4b30-88e9-cfc850b852ab.jpg?1783920474"),
            "232c" to AttractionFace(setOf(4, 6), "https://cards.scryfall.io/normal/front/8/a/8a4da5c2-17e8-4fa1-a8b2-d8ec4ff585d8.jpg?1783920472"),
            "232d" to AttractionFace(setOf(5, 6), "https://cards.scryfall.io/normal/front/e/3/e371d860-aaf1-4a81-b607-f5494921e55f.jpg?1783920472"),
        )
        rarity = Rarity.UNCOMMON
        collectorNumber = "232a"
        artist = "Greg Bobrowski"
        flavorText = "\"I had to wrestle a squirrel for it, but I won!\""
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f07c39f7-5c3e-40f6-b584-458b65282a7e.jpg?1783920472"
    }
}
