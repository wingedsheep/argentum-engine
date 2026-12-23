package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val WallOfKelp = card("Wall of Kelp") {
    manaCost = "{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Plant Wall"
    power = 0
    toughness = 3
    oracleText = "Defender (This creature can't attack.)\n" +
        "{U}{U}, {T}: Create a 0/1 blue Plant Wall creature token with defender named Kelp."

    keywords(Keyword.DEFENDER)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}{U}"), Costs.Tap)
        effect = Effects.CreateToken(
            power = 0, toughness = 1,
            colors = setOf(Color.BLUE),
            creatureTypes = setOf("Plant", "Wall"),
            keywords = setOf(Keyword.DEFENDER),
            name = "Kelp"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Alan Rabinowitz"
        flavorText = "\"Ya can eat it or ya can weave it, but ya can't fight in it.\"\n—Zeki, Reef Pirate"
        imageUri = "https://cards.scryfall.io/normal/front/5/2/52ff5051-e24b-4453-aaae-ed4f2bf213ab.jpg?1783947293"
    }
}
