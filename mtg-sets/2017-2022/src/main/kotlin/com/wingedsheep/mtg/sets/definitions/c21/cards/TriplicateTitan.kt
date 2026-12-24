package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val TriplicateTitan = card("Triplicate Titan") {
    manaCost = "{9}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    power = 9
    toughness = 9
    oracleText = "Flying, vigilance, trample\n" +
        "When this creature dies, create a 3/3 colorless Golem artifact creature token with flying, a 3/3 " +
        "colorless Golem artifact creature token with vigilance, and a 3/3 colorless Golem artifact " +
        "creature token with trample."

    keywords(Keyword.FLYING, Keyword.VIGILANCE, Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.CreateTokensTogether(
            Effects.CreateToken(
                power = 3,
                toughness = 3,
                creatureTypes = setOf("Golem"),
                artifactToken = true,
                keywords = setOf(Keyword.FLYING),
                imageUri = "https://cards.scryfall.io/normal/front/c/6/c6a3a35a-ebd8-47e5-a5ed-c736b8bed968.jpg?1783927196",
            ),
            Effects.CreateToken(
                power = 3,
                toughness = 3,
                creatureTypes = setOf("Golem"),
                artifactToken = true,
                keywords = setOf(Keyword.VIGILANCE),
                imageUri = "https://cards.scryfall.io/normal/front/f/2/f27efb56-7fd4-4d0e-b641-a152b3ef8953.jpg?1783927195",
            ),
            Effects.CreateToken(
                power = 3,
                toughness = 3,
                creatureTypes = setOf("Golem"),
                artifactToken = true,
                keywords = setOf(Keyword.TRAMPLE),
                imageUri = "https://cards.scryfall.io/normal/front/4/0/40c50c6d-5116-4acb-89d3-f27efb20d336.jpg?1783927195",
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "79"
        artist = "Andrew Mar"
        imageUri = "https://cards.scryfall.io/normal/front/5/6/568dd5a6-86f4-4039-87d7-812120c8ab94.jpg?1783927584"
    }
}
