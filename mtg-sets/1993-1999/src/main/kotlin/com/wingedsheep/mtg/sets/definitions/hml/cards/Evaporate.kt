package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Evaporate = card("Evaporate") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Evaporate deals 1 damage to each white and/or blue creature."

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.withAnyColor(Color.WHITE, Color.BLUE)),
            Effects.DealDamage(1, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "74"
        artist = "Alan Rabinowitz"
        flavorText = "\"The body is a temple with a foundation of sand.\"\n—Autumn Willow"
        imageUri = "https://cards.scryfall.io/normal/front/a/3/a3c99939-4854-4e28-a142-4cb7f89fe898.jpg?1783947283"
        ruling("2004-10-04", "A creature which is both blue and white only takes one damage.")
    }
}
