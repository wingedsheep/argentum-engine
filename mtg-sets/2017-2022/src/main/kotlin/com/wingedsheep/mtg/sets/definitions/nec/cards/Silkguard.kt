package com.wingedsheep.mtg.sets.definitions.nec.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Silkguard = card("Silkguard") {
    manaCost = "{X}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Put a +1/+1 counter on each of up to X target creatures you control.\n" +
        "Auras, Equipment, and modified creatures you control gain hexproof until end of turn. (Equipment, " +
        "Auras you control, and counters are modifications.)"

    spell {
        targets(TargetFilter.CreatureYouControl, optional = true, dynamicMaxCount = DynamicAmounts.xValue())
        val shielded = ((GameObjectFilter.Any.withSubtype("Aura") or GameObjectFilter.Any.withSubtype("Equipment")) or
            GameObjectFilter.Creature.withStatePredicate(StatePredicate.IsModified)).youControl()
        effect = Effects.ForEachTarget(
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.ContextTarget(0))
        ) then Patterns.Group.grantKeywordToAll(Keyword.HEXPROOF, GroupFilter(shielded))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Dan Murayama Scott"
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d4373a89-b571-46e2-9021-02aa4cdbb3b0.jpg?1783923987"
        ruling("2022-02-18", "A creature with a counter on it is considered modified no matter what kind of counter it is or which player put it on that creature.")
        ruling("2022-02-18", "A creature that is equipped is considered modified no matter who controls the Equipment that's attached to it.")
        ruling("2022-02-18", "An Aura controlled by an opponent does not cause a creature you control to be modified.")
    }
}
