package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val YouLiveOnlyBecauseIWillIt = card("You Live Only Because I Will It") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, you may redistribute any number of life totals. (Each affected player or team gets one of those life totals back.)"

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        effect = Effects.May(Effects.RedistributeLifeTotals())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "362"
        artist = "Samuel Araya"
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3feca7ae-e3ab-42a7-812a-b7729af00318.jpg?1783909531"
        ruling("2024-09-20", "In a game with shared life totals (such as a game of Commander Archenemy), each team has a single life total.")
        ruling("2024-09-20", "When life totals are redistributed, each player gains or loses the amount of life necessary to equal the other player's life total. For example, if one player has 10 life and the other has 17 life, the first player gains 7 life and the other one loses 7 life. Replacement effects may modify these gains and losses, and triggered abilities may trigger on them.")
        ruling("2024-09-20", "You choose which player or team gets which life total when the ability resolves.")
    }
}
