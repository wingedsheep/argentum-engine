package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantCardType
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheFleshIsWeak = card("The Flesh Is Weak") {
    manaCost = "{2}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, put a +1/+1 counter on each creature you control.\n" +
        "Creatures you control with +1/+1 counters on them are artifacts in addition to their other types.\n" +
        "Nonartifact creatures get -1/-1."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl, Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity))
    }

    staticAbility {
        ability = GrantCardType("ARTIFACT", GroupFilter(GameObjectFilter.Creature.youControl().withCounter(CounterType.PLUS_ONE_PLUS_ONE)))
    }

    staticAbility {
        ability = ModifyStats(-1, -1, GroupFilter(GameObjectFilter.Creature.nonartifact()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "122★"
        artist = "Games Workshop"
        imageUri = "https://cards.scryfall.io/normal/front/4/1/4161834d-54ca-4e84-a7c7-bb9c42047e90.jpg?1783920850"
        ruling("2022-10-07", "The same happens if a nonartifact creature you control with no +1/+1 counters on it has damage marked on it equal to its toughness minus 1. For example, if a 5/5 creature was dealt 4 damage earlier in the turn and its controller resolves The Flesh Is Weak, that creature will die before the +1/+1 counter is placed on it.")
        ruling("2022-10-07", "If The Flesh is Weak enters the battlefield while you control a nonartifact creature with 1 toughness and no +1/+1 counters on it, the last ability will cause its toughness to become 0 and it will die before the first ability can put a counter on it.")
    }
}
