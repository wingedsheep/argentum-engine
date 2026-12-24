package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val XolatoyacTheSmilingFlood = card("Xolatoyac, the Smiling Flood") {
    manaCost = "{4}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Salamander Serpent"
    power = 6
    toughness = 6
    oracleText = "Whenever Xolatoyac enters or attacks, put a flood counter on target land. That land is an Island " +
        "in addition to its other types for as long as it has a flood counter on it.\n" +
        "At the beginning of your end step, untap each permanent you control with a counter on it."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        val t = target(TargetFilter.Land)
        effect = Effects.AddCounters(CounterType.FLOOD, 1, t) then
            Effects.AddSubtype("Island", t, Duration.WhileAffectedHasCounter(CounterType.FLOOD))
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Patterns.Group.untapGroup(GroupFilter(GameObjectFilter.Permanent.youControl().withAnyCounter()))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "8"
        artist = "Campbell White"
        imageUri = "https://cards.scryfall.io/normal/front/1/4/1444a798-4e94-4bcc-b16a-0f20334f2550.jpg?1783913936"
        ruling("2023-11-10", "The land stays an Island until the flood counter is removed, even if Xolatoyac, the Smiling Flood leaves the battlefield.")
        ruling("2023-11-10", "The land retains any land types and abilities it already had. An Island has the ability \"{T}: Add {U}.\"")
    }
}
