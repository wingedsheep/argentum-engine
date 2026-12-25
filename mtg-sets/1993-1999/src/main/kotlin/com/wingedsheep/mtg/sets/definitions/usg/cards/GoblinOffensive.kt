package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val GoblinOffensive = card("Goblin Offensive") {
    manaCost = "{X}{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Create X 1/1 red Goblin creature tokens."

    spell {
        effect = Effects.CreateToken(
            count = DynamicAmounts.xValue(),
            power = 1,
            toughness = 1,
            colors = setOf(Color.RED),
            creatureTypes = setOf("Goblin")
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "192"
        artist = "Carl Critchlow"
        flavorText = "They certainly are."
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e9813857-5527-4499-af86-758a5971e21a.jpg?1783946329"
        ruling("2022-06-10", "The tokens are named \"Goblin Token\" and have the creature type \"Goblin.\"")
    }
}
