package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.haunt
import com.wingedsheep.sdk.model.Rarity

val BelfrySpirit = card("Belfry Spirit") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spirit"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "Haunt (When this creature dies, exile it haunting target creature.)\n" +
        "When this creature enters or the creature it haunts dies, create two 1/1 black Bat creature tokens with flying."

    keywords(Keyword.FLYING)

    haunt {
        effect = Effects.CreateToken(
            count = 2, power = 1, toughness = 1,
            colors = setOf(Color.BLACK),
            creatureTypes = setOf("Bat"),
            keywords = setOf(Keyword.FLYING),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "2"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/5/5/556e4e71-b149-49c8-8a22-83660bef57bb.jpg"
    }
}
