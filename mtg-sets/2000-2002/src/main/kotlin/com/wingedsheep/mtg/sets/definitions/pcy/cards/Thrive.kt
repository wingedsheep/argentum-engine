package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Thrive = card("Thrive") {
    manaCost = "{X}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Put a +1/+1 counter on each of X target creatures."

    spell {
        targets(TargetFilter.Creature, exactly = DynamicAmounts.xValue())
        effect = Effects.ForEachTarget(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "129"
        artist = "Mike Ploog"
        flavorText = "\"We wait and watch, and as we prepare for war, we grow strong.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9cb20099-fc53-4fdf-86f4-d7d8155c2af1.jpg?1783945769"
        ruling("2004-10-04", "It means X different creatures. You can't give more than one +1/+1 counter to a creature with this spell.")
    }
}
