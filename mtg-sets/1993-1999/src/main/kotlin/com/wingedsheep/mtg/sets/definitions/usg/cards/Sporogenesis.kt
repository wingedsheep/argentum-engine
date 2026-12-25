package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Sporogenesis = card("Sporogenesis") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, you may put a fungus counter on target nontoken creature.\n" +
        "Whenever a creature with a fungus counter on it dies, create a 1/1 green Saproling creature token " +
        "for each fungus counter on that creature.\n" +
        "When this enchantment leaves the battlefield, remove all fungus counters from all creatures."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val t = target(TargetFilter.Creature.nontoken())
        effect = Effects.May(Effects.AddCounters(CounterType.FUNGUS, 1, t))
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.withCounter(CounterType.FUNGUS)).dies()
        effect = Effects.CreateToken(
            count = DynamicAmounts.countersOn(EffectTarget.TriggeringEntity, CounterType.FUNGUS),
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Saproling")
        )
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature), Effects.RemoveAllCountersOfType(CounterType.FUNGUS, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "273"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/8/3/839d969b-b1f7-4978-b00c-db0766161f63.jpg?1783946311"
        ruling("2004-10-04", "If a non-creature with fungus counters on it leaves the battlefield, there is no effect.")
        ruling("2004-10-04", "If more than one Sporogenesis is on the battlefield and a creature with fungus counters on it leaves the battlefield, each Sporogenesis will put a Saproling onto the battlefield for each counter. In other words if there are N copies of Sporogenesis and the creature had M fungus counters, you get N * M Saprolings.")
        ruling("2004-10-04", "If one Sporogenesis leaves the battlefield, all fungus counters are removed even if other Sporogenesis cards are on the battlefield.")
        ruling("2004-10-04", "Adding a counter is optional. If you forget to add one during your upkeep, you cannot back up and add one later.")
    }
}
