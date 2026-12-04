package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Wurmcoil Engine
 * {6}
 * Artifact Creature — Phyrexian Wurm
 * 6/6
 * Deathtouch, lifelink
 * When this creature dies, create a 3/3 colorless Phyrexian Wurm artifact creature token with
 * deathtouch and a 3/3 colorless Phyrexian Wurm artifact creature token with lifelink.
 */
val WurmcoilEngine = card("Wurmcoil Engine") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Phyrexian Wurm"
    power = 6
    toughness = 6
    oracleText = "Deathtouch, lifelink\n" +
        "When this creature dies, create a 3/3 colorless Phyrexian Wurm artifact creature token with " +
        "deathtouch and a 3/3 colorless Phyrexian Wurm artifact creature token with lifelink."

    keywords(Keyword.DEATHTOUCH, Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.CreateTokensTogether(
            Effects.CreateToken(
                power = 3,
                toughness = 3,
                creatureTypes = setOf("Phyrexian", "Wurm"),
                keywords = setOf(Keyword.DEATHTOUCH),
                artifactToken = true,
                imageUri = "https://cards.scryfall.io/normal/front/3/e/3e46e703-2157-41e5-9c21-c17af43e0d3f.jpg?1783941680"
            ),
            Effects.CreateToken(
                power = 3,
                toughness = 3,
                creatureTypes = setOf("Phyrexian", "Wurm"),
                keywords = setOf(Keyword.LIFELINK),
                artifactToken = true,
                imageUri = "https://cards.scryfall.io/normal/front/e/e/ee53b9a0-8e07-404d-87ae-ff8397a0ba29.jpg?1783941680"
            )
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "223"
        artist = "Raymond Swanland"
        imageUri = "https://cards.scryfall.io/normal/front/3/3/33672990-4860-4aa6-ac1b-f9da66f5da59.jpg?1783941691"
    }
}
