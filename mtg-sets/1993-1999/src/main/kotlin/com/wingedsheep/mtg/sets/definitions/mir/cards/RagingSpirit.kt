package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RagingSpirit = card("Raging Spirit") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Spirit"
    power = 3
    toughness = 3
    oracleText = "{2}: This creature becomes colorless until end of turn."

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.ChangeColor(EffectTarget.Self, colors = emptySet())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "188"
        artist = "Scott M. Fischer"
        flavorText = "\"Its burning power is more elusive than shade on the Unyaro Plains, more perilous than the horn of a rhino.\"\n—Akin, seasoned askari"
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a196c21b-e9f5-4ae8-8a1e-668685ef4cf0.jpg?1783947073"
    }
}
