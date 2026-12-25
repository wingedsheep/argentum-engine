package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NovaFlame = card("Nova Flame") {
    manaCost = "{X}{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Put X +1/+1 counters on target creature you control. It deals damage equal to its power to each " +
        "other creature."

    spell {
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.castX(), t) then
            Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature).otherThanTarget(), Effects.DealDamage(DynamicAmounts.powerOf(t), EffectTarget.IterationEntity, damageSource = t))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "57"
        artist = "Erikas Perl"
        flavorText = "The Human Torch channels every iota of his power into a single burst—a burst that rivals the energies of an exploding star!"
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b5f713f-6ad9-445e-ae4c-56250bb3aecb.jpg?1783903280"
    }
}
