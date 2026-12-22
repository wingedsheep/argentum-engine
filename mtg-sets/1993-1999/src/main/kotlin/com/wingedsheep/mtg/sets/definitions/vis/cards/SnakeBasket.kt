package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

val SnakeBasket = card("Snake Basket") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{X}, Sacrifice this artifact: Create X 1/1 green Snake creature tokens. Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.SacrificeSelf)
        timing = TimingRule.SorcerySpeed
        effect = Effects.CreateToken(
            count = DynamicAmounts.xValue(),
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Snake")
        )
        description = "{X}, Sacrifice this artifact: Create X 1/1 green Snake creature tokens. Activate only as a sorcery."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "155"
        artist = "Roger Raupp"
        flavorText = "\"Uh, does anyone have a flute?\"\n—Rana, Suq'Ata market fool"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bfda9a16-9cdb-494a-b662-ac24e3b89d0c.jpg?1783946972"
        ruling("2006-02-01", "It used to make Cobra tokens. Now it makes Snake tokens.")
    }
}
