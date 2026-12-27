package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Gristleback = card("Gristleback") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Boar Beast"
    power = 2
    toughness = 2
    oracleText = "Bloodthirst 1 (If an opponent was dealt damage this turn, this creature enters with a +1/+1 counter on it.)\n" +
        "Sacrifice this creature: You gain life equal to this creature's power."

    replacementEffect(Patterns.Mechanic.bloodthirst(1))

    activatedAbility {
        cost = Costs.SacrificeSelf
        effect = Effects.GainLife(DynamicAmounts.sourcePower())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "87"
        artist = "Lars Grant-West"
        flavorText = "Loyal in battle, hearty in stew."
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b82f763a-c960-4b59-8c77-f3bea7bd8c8b.jpg"
    }
}
