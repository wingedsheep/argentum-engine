package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PhantasmalMount = card("Phantasmal Mount") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion Horse"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "{T}: Target creature you control with toughness 2 or less gets +1/+1 and gains flying until end " +
        "of turn. When this creature leaves the battlefield this turn, sacrifice that creature. When the " +
        "creature leaves the battlefield this turn, sacrifice this creature."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter.CreatureYouControl.toughnessAtMost(2))
        effect = Effects.ModifyStats(1, 1, creature) then Effects.GrantKeyword(Keyword.FLYING, creature) then
            Effects.CreateDelayedTrigger(
                trigger = Triggers.self.leaves(),
                watchedTarget = EffectTarget.Self,
                effect = Effects.SacrificeTarget(creature)
            ) then Effects.CreateDelayedTrigger(
                trigger = Triggers.self.leaves(),
                watchedTarget = creature,
                effect = Effects.SacrificeTarget(EffectTarget.Self)
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "88"
        artist = "Melissa A. Benson"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/75afdbe6-a3f9-49cf-b4ef-f370e518e960.jpg?1783947511"
        ruling("2008-10-01", "If the ability resolves, then the targeted creature’s toughness becomes greater than 2 later, Phantasmal Mount’s effect will not end. (The ability checks whether the creature has toughness 2 or less only at the time you activate it and the time it resolves.)")
    }
}
