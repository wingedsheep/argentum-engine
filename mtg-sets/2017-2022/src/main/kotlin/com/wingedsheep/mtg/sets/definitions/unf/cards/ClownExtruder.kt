package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.AttractionFace
import com.wingedsheep.sdk.model.Rarity

val ClownExtruder = card("Clown Extruder") {
    colorIdentity = ""
    typeLine = "Artifact — Attraction"
    oracleText = "Visit — Create a 1/1 white Clown Robot artifact creature token."

    triggeredAbility {
        trigger = Triggers.you.visitsThisAttraction()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, colors = setOf(Color.WHITE),
            creatureTypes = setOf("Clown", "Robot"), artifactToken = true
        )
    }

    metadata {
        attractionFaces = mapOf(
            "204a" to AttractionFace(setOf(2, 6), "https://cards.scryfall.io/normal/front/5/4/54cd6f28-11b0-4d69-bc2c-9050c2478b1d.jpg?1783920519"),
            "204b" to AttractionFace(setOf(3, 6), "https://cards.scryfall.io/normal/front/f/8/f8e23dec-67c1-446a-b599-2a8ea8f7c716.jpg?1783920519"),
            "204c" to AttractionFace(setOf(4, 6), "https://cards.scryfall.io/normal/front/f/e/fe8e8c2a-62bd-4c12-b2c2-287b8ef68b53.jpg?1783920519"),
            "204d" to AttractionFace(setOf(5, 6), "https://cards.scryfall.io/normal/front/0/a/0accf374-76ed-4829-9fb2-87d6a411b0dc.jpg?1783920519"),
        )
        rarity = Rarity.COMMON
        collectorNumber = "204a"
        artist = "Marco Bucci"
        flavorText = "The sound it makes is indescribable and unsettling, but it does make a great clown."
        imageUri = "https://cards.scryfall.io/normal/front/5/4/54cd6f28-11b0-4d69-bc2c-9050c2478b1d.jpg?1783920519"
    }
}
