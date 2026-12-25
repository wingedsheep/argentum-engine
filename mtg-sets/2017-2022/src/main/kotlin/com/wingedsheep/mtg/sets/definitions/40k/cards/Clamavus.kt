package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Clamavus = card("Clamavus") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Tyranid Artificer"
    power = 3
    toughness = 3
    oracleText = "Proclamator Hailer — Each creature you control gets +1/+1 for each +1/+1 counter on it."

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.AllCreaturesYouControl,
            powerBonus = DynamicAmounts.countersOn(EffectTarget.AffectedEntity, CounterType.PLUS_ONE_PLUS_ONE),
            toughnessBonus = DynamicAmounts.countersOn(EffectTarget.AffectedEntity, CounterType.PLUS_ONE_PLUS_ONE)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "90★"
        artist = "Adrián Rodríguez Pérez"
        flavorText = "\"The star-born approach! Their holy angels descend! Take up arms, my brothers and sisters, for the Day of Ascension is upon us!\""
        imageUri = "https://cards.scryfall.io/normal/front/0/6/06b0d9da-01c9-4af7-a77a-8d7e65061626.jpg?1783920879"
    }
}
