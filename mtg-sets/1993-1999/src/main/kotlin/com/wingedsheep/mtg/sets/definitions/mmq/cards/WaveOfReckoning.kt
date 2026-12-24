package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WaveOfReckoning = card("Wave of Reckoning") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Each creature deals damage to itself equal to its power."

    spell {
        effect = Effects.ForEachInGroup(GroupFilter.AllCreatures, Effects.DealDamage(
            DynamicAmounts.powerOf(EffectTarget.IterationEntity), EffectTarget.IterationEntity, damageSource = EffectTarget.IterationEntity
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "56"
        artist = "Bradley Williams"
        flavorText = "Inner conflict can defeat a soldier more quickly than any army."
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0b101b5e-d478-4686-b3cf-bdc545f089e5.jpg?1783945972"
    }
}
