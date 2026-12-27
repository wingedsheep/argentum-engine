package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KitsuneLoreweaver = card("Kitsune Loreweaver") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Fox Cleric"
    power = 2
    toughness = 1
    oracleText = "{1}{W}: This creature gets +0/+X until end of turn, where X is the number of cards in your hand."

    activatedAbility {
        cost = Costs.Mana("{1}{W}")
        effect = Effects.ModifyStats(DynamicAmounts.fixed(0), DynamicAmounts.cardsInYourHand(), EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "17"
        artist = "Eric Polak"
        flavorText = "\"Know your history. The lessons of the past will shield you in times of doubt.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c11d4490-fe4f-4526-befd-f4c9c22c76a6.jpg?1783944170"
    }
}
