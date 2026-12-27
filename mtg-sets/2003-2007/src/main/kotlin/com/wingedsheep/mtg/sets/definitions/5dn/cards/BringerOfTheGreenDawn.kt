package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SelfAlternativeCost

val BringerOfTheGreenDawn = card("Bringer of the Green Dawn") {
    manaCost = "{7}{G}{G}"
    colorIdentity = "WUBRG"
    typeLine = "Creature — Bringer"
    power = 5
    toughness = 5
    oracleText = "You may pay {W}{U}{B}{R}{G} rather than pay this spell's mana cost.\n" +
        "Trample\n" +
        "At the beginning of your upkeep, you may create a 3/3 green Beast creature token."

    selfAlternativeCost = SelfAlternativeCost(ManaCost.parse("{W}{U}{B}{R}{G}"))

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(
            Effects.CreateToken(
                power = 3,
                toughness = 3,
                colors = setOf(Color.GREEN),
                creatureTypes = setOf("Beast")
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "83"
        artist = "Jim Murray"
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bc208f3e-5a6a-4fae-8a7c-2bed28ad0c41.jpg?1783944391"
    }
}
