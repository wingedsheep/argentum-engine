package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HammerheadMaggiaBoss = card("Hammerhead, Maggia Boss") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Rogue Villain"
    power = 2
    toughness = 1
    oracleText = "Sacrifice another creature or artifact: Put a +1/+1 counter on Hammerhead."

    activatedAbility {
        cost = Costs.SacrificeAnother(GameObjectFilter.CreatureOrArtifact)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "659"
        artist = "David Palumbo"
        flavorText = "\"This city is wide open, just itching for someone to come along and take it.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6db3ce7b-2d31-4cee-bc4a-966b12643759.jpg?1783903063"
    }
}
