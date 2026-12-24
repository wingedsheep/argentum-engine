package com.wingedsheep.mtg.sets.definitions.mic.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity

val DrownInDreams = card("Drown in Dreams") {
    manaCost = "{X}{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Choose one. If you control a commander as you cast this spell, you may choose both instead.\n" +
        "• Target player draws X cards.\n" +
        "• Target player mills twice X cards."

    spell {
        modal(
            chooseCount = 2,
            minChooseCount = 1,
            dynamicChooseCount = DynamicAmounts.conditional(Conditions.YouControlACommander, 2, 1)
        ) {
            mode("Target player draws X cards") {
                val player = target(Targets.Player)
                effect = Effects.DrawCards(DynamicAmounts.xValue(), player)
            }
            mode("Target player mills twice X cards") {
                val player = target(Targets.Player)
                effect = Patterns.Library.mill(DynamicAmounts.xValue() * 2, player)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Olena Richards"
        flavorText = "\"Within our minds are limitless depths. Dive down, but don't forget to surface.\"\n—Teferi"
        imageUri = "https://cards.scryfall.io/normal/front/a/f/af4d5acb-12d6-46d7-aaf9-3ace1520825a.jpg?1783925379"
        ruling("2021-09-24", "You may target the same player with both modes or target different players. The effects happen in the order they're listed on the card.")
        ruling("2021-09-24", "Controlling a commander means that you control a permanent on the battlefield that is someone's commander. It can be yours or another player's. Controlling a commander spell on the stack will not allow you to choose both modes.")
    }
}
