package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SleddingOtterPenguin = card("Sledding Otter-Penguin") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Otter Bird"
    power = 2
    toughness = 3
    oracleText = "{3}: Put a +1/+1 counter on this creature."

    activatedAbility {
        cost = Costs.Mana("{3}")
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "218"
        artist = "Maojin Lee"
        flavorText = "Otter-penguins often play with humans, carrying them on their backs as they sled down snowy embankments."
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d3e0f159-029d-4177-8f20-c96eca0a421c.jpg?1783904787"
    }
}
