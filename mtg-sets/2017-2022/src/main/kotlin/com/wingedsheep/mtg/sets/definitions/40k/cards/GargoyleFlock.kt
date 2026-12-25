package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val GargoyleFlock = card("Gargoyle Flock") {
    manaCost = "{2}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Creature — Tyranid Gargoyle"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Skyswarm — At the beginning of your end step, if a creature entered the battlefield under your " +
        "control this turn, create a 1/1 blue Tyranid Gargoyle creature token with flying."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = Conditions.CreaturesEnteredThisTurn()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Tyranid", "Gargoyle"),
            colors = setOf(Color.BLUE),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/2/0/20171707-0670-42dd-a6c4-f0aa56fc0cd1.jpg?1783920666"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "123"
        artist = "Nikola Matkovic"
        flavorText = "They dive screaming on defensive lines, sowing chaos before the main assault begins."
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0b8c7302-a5ae-484e-8ba5-397ffeb3b19c.jpg?1783920850"
    }
}
