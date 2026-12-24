package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VitalityHunter = card("Vitality Hunter") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Nightmare"
    power = 3
    toughness = 4
    oracleText = "Lifelink\n" +
        "{X}{W}{W}: Monstrosity X. (If this creature isn't monstrous, put X +1/+1 counters on it and it " +
        "becomes monstrous.)\n" +
        "When this creature becomes monstrous, put a lifelink counter on each of up to X target creatures."

    keywords(Keyword.LIFELINK)

    activatedAbility {
        cost = Costs.Mana("{X}{W}{W}")
        effect = Effects.Monstrosity(DynamicAmounts.xValue())
    }

    triggeredAbility {
        trigger = Triggers.self.becomesMonstrous()
        targets(TargetFilter.Creature, optional = true, dynamicMaxCount = DynamicAmounts.xValue())
        effect = Effects.ForEachTarget(Effects.AddCounters(CounterType.LIFELINK, 1, EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Tomasz Jedruszek"
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2bec0d43-f321-49eb-9402-83632d00d4be.jpg?1783931223"
        ruling("2020-04-17", "Monstrous isn’t an ability that a creature has. It’s just something true about that creature. If the creature stops being a creature, loses its abilities, or loses its +1/+1 counters, it will continue to be monstrous.")
        ruling("2020-04-17", "Once a creature becomes monstrous, it can’t become monstrous again. If the creature is already monstrous when the monstrosity ability resolves, nothing happens.")
    }
}
