package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SephirothFallenHero = card("Sephiroth, Fallen Hero") {
    manaCost = "{3}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Human Avatar Soldier"
    power = 7
    toughness = 5
    oracleText = "Jenova Cells — Whenever Sephiroth attacks, you may put a cell counter on target creature. Until " +
        "end of turn, each modified creature you control has base power and toughness 7/5. (Equipment, " +
        "Auras you control, and counters are modifications.)\n" +
        "The Reunion — {3}, Sacrifice a modified creature: Return this card from your graveyard to the " +
        "battlefield tapped."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.Creature)
        effect = Effects.May(Effects.AddCounters(CounterType.CELL, 1, t)) then
            Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.youControl().withStatePredicate(StatePredicate.IsModified)), Effects.SetBasePowerAndToughness(7, 5, EffectTarget.IterationEntity))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Sacrifice(GameObjectFilter.Creature.withStatePredicate(StatePredicate.IsModified)))
        effect = Effects.Move(EffectTarget.Self, Zone.BATTLEFIELD, ZonePlacement.Tapped, fromZone = Zone.GRAVEYARD)
        activateFromZone = Zone.GRAVEYARD
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "92"
        artist = "Ittoku"
        imageUri = "https://cards.scryfall.io/normal/front/d/f/df919eb8-9eff-4777-9c46-94c795cda918.jpg?1783906343"
        ruling("2025-06-06", "An Aura controlled by another player does not cause a creature you control to be modified.")
        ruling("2025-06-06", "A creature that is equipped is considered modified no matter who controls the Equipment that's attached to it.")
        ruling("2025-06-06", "A creature with a counter on it is considered modified no matter what kind of counter it is or which player put it on that creature.")
        ruling("2025-06-06", "Sephiroth's first ability will overwrite any previous effects that set the creature's power and toughness to specific numbers. Effects that otherwise modify its power and toughness will still apply no matter when they took effect. The same is true for +1/+1 counters.")
    }
}
