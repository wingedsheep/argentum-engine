package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule

val IlluminorSzeras = card("Illuminor Szeras") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Artifact Creature — Necron"
    power = 3
    toughness = 3
    oracleText = "Secrets of the Soul — {T}, Sacrifice another creature: Add an amount of {B} equal to the " +
        "sacrificed creature's mana value."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeAnother(GameObjectFilter.Creature))
        effect = Effects.AddMana(Color.BLACK, DynamicAmounts.sacrificedManaValue())
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37★"
        artist = "Darren Tan"
        flavorText = "\"Immortality is not quite the same as invulnerability, but it is close enough.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bc0cc588-f134-41f3-bf5c-aca24518c71a.jpg?1783920924"
        ruling("2022-10-07", "Use the mana value of the sacrificed creature as it last existed on the battlefield to determine the amount of {B} to add.")
    }
}
