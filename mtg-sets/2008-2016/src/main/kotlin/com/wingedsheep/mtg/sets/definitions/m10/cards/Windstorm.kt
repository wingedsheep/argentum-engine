package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.dsl.Effects

/**
 * Windstorm
 * {X}{G}
 * Instant
 * Windstorm deals X damage to each creature with flying.
 */
val Windstorm = card("Windstorm") {
    manaCost = "{X}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Windstorm deals X damage to each creature with flying."

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreatures.withKeyword(Keyword.FLYING),
            Effects.DealDamage(DynamicAmounts.xValue(), EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "205"
        artist = "Rob Alexander"
        flavorText = "\"We don't like interlopers and thieves cluttering our skies.\" —Dionus, elvish archdruid"
        imageUri = "https://cards.scryfall.io/normal/front/e/e/ee3768ec-bb3b-44dc-9fa3-7cb3d3ee9f8c.jpg?1783942358"
    }
}
