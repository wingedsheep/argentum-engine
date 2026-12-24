package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity

val CommandersInsight = card("Commander's Insight") {
    manaCost = "{X}{U}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Target player draws X cards plus an additional card for each time they've cast a commander from " +
        "the command zone this game."

    spell {
        val t = target(Targets.Player)
        effect = Effects.DrawCards(DynamicAmounts.xValue() + DynamicAmounts.commanderCastCount(t.asPlayer), t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Mike Jordana"
        flavorText = "No amount of solitary studying can replace a master's tutelage."
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a70d1553-40f4-42ce-a02e-e42525f9d75e.jpg?1783927604"
    }
}
