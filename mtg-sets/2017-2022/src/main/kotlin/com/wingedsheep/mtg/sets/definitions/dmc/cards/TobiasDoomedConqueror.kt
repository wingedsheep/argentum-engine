package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val TobiasDoomedConqueror = card("Tobias, Doomed Conqueror") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Human Soldier"
    power = 3
    toughness = 2
    oracleText = "Flash\n" +
        "When Tobias dies, for each nontoken creature you controlled that died this turn, create a 2/2 " +
        "black Zombie creature token."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = DynamicAmounts.nonTokenCreaturesDiedThisTurn(),
            creatureTypes = setOf("Zombie"),
            colors = setOf(Color.BLACK),
            imageUri = "https://cards.scryfall.io/normal/front/d/a/dac26fe3-b44c-4385-ad74-d348c33e151c.jpg?1783921128"
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "45"
        artist = "Dmitry Burmak"
        flavorText = "Tobias spent decades tormenting pirates on the open sea and decades more dancing lifelessly beneath it."
        imageUri = "https://cards.scryfall.io/normal/front/a/f/afcb1feb-e957-42e7-b05a-48f26bda7b76.jpg?1783921460"
    }
}
