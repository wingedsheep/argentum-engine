package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.JoinAttackOf
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MagneticWeb = card("Magnetic Web") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "If a creature with a magnet counter on it attacks, all creatures with magnet counters on them " +
        "attack if able.\n" +
        "Whenever a creature with a magnet counter on it attacks, all creatures with magnet counters on " +
        "them block that creature this turn if able.\n" +
        "{1}, {T}: Put a magnet counter on target creature."

    val magnetized = GameObjectFilter.Creature.withCounter(CounterType.MAGNET)

    staticAbility {
        ability = MustAttack(GroupFilter(magnetized), joins = JoinAttackOf.AnyMember)
    }

    triggeredAbility {
        trigger = Triggers.a(magnetized).attacks()
        effect = Effects.ForEachInGroup(
            GroupFilter(magnetized),
            Effects.ForceBlock(EffectTarget.IterationEntity, EffectTarget.TriggeringEntity)
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.MAGNET, 1, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "295"
        artist = "Adam Rex"
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9f3c7309-4efb-49ce-a9cc-a8f7b04c1a15.jpg?1783946602"
    }
}
