package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.FreeCyclingCosts
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

val GaviNestWarden = card("Gavi, Nest Warden") {
    manaCost = "{2}{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Creature — Human Shaman"
    power = 2
    toughness = 5
    oracleText = "You may pay {0} rather than pay the cycling cost of the first card you cycle each turn.\n" +
        "Whenever you draw your second card each turn, create a 2/2 red and white Dinosaur Cat creature " +
        "token."

    staticAbility {
        ability = FreeCyclingCosts
        condition = Conditions.CompareAmounts(DynamicAmounts.cardsCycledThisTurn(), ComparisonOperator.EQ, 0)
    }

    triggeredAbility {
        trigger = Triggers.you.drawsNth(2)
        effect = Effects.CreateToken(
                power = 2,
                toughness = 2,
                colors = setOf(Color.RED, Color.WHITE),
                creatureTypes = setOf("Dinosaur", "Cat"),
                imageUri = "https://cards.scryfall.io/normal/front/c/b/cb87f3e1-f4ba-459d-9bb9-6651fe073a0a.jpg?1783931098",
            )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "7"
        artist = "Randy Vargas"
        flavorText = "A mother's love transcends species."
        imageUri = "https://cards.scryfall.io/normal/front/8/0/80bc07d5-bdbb-4a6d-8958-0c172ea80245.jpg?1783931232"
        ruling("2020-04-17", "The triggered ability can trigger only once each turn. It doesn’t matter Gavi was on the battlefield when the first card was drawn. If it’s not on the battlefield when the second card is drawn, the ability can’t trigger at all that turn. It won’t trigger when the third or fourth card is drawn.")
        ruling("2020-04-17", "Gavi’s first ability considers the entire turn. If you cycle a card then have Gavi come under your control, you can’t pay {0} to cycle your second card.")
        ruling("2020-04-17", "If a spell or ability causes you to put cards into your hand without specifically using the word “draw,” it’s not a card drawn.")
        ruling("2020-04-17", "If a cycling cost includes {X} and you pay an alternative activation cost of {0} instead, X is 0.")
    }
}
