package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val BloodscaleProwler = card("Bloodscale Prowler") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Lizard Warrior"
    power = 3
    toughness = 1
    oracleText = "Bloodthirst 1 (If an opponent was dealt damage this turn, this creature enters with a +1/+1 counter on it.)"

    replacementEffect(Patterns.Mechanic.bloodthirst(1))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "64"
        artist = "Lars Grant-West"
        flavorText = "It tracks its victims by the scent of their breath, preferring to dine on those who recently ate well."
        imageUri = "https://cards.scryfall.io/normal/front/8/1/8197cc43-c787-4372-81dc-759a9fe24708.jpg"
    }
}
