package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val LiegeOfTheHollows = card("Liege of the Hollows") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spirit"
    power = 3
    toughness = 4
    oracleText = "When this creature dies, each player may pay any amount of mana. Then each player creates a " +
        "number of 1/1 green Squirrel creature tokens equal to the amount of mana they paid this way."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.EachPlayerMayPayX(
            then = Effects.CreateToken(
                count = DynamicAmounts.xValue(),
                power = 1,
                toughness = 1,
                colors = setOf(Color.GREEN),
                creatureTypes = setOf("Squirrel")
            ),
            prompt = "Pay any amount of mana for that many 1/1 green Squirrels?"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "131"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/d/f/dff4512b-8244-4e38-bffb-0062a97d9531.jpg?1783946719"
        ruling("2008-04-01", "The player whose turn it is pays any amount of mana they want, then each other player in turn order does the same, then all the Squirrel tokens are put onto the battlefield at the same time.")
    }
}
