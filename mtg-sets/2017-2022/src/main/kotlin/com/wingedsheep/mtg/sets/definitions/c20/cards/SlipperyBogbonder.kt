package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SlipperyBogbonder = card("Slippery Bogbonder") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Druid"
    power = 3
    toughness = 3
    oracleText = "Flash\n" +
        "Hexproof\n" +
        "When this creature enters, put a hexproof counter on target creature. Then move any number of " +
        "counters from among creatures you control onto that creature."

    keywords(Keyword.FLASH, Keyword.HEXPROOF)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.HEXPROOF, 1, t) then Effects.MoveChosenCountersToTarget(
            source = EffectTarget.GroupRef(GroupFilter.AllCreaturesYouControl),
            destination = t,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "66"
        artist = "Mila Pesic"
        imageUri = "https://cards.scryfall.io/normal/front/c/2/c2f9c4a7-ea53-4da0-9746-2195579f98f6.jpg?1783931208"
        ruling("2020-04-17", "You may choose to move zero counters.")
        ruling("2020-04-17", "You choose which counters to move as Slippery Bogbonder's triggered ability resolves.")
        ruling("2020-04-17", "You can't move counters from the target creature to itself.")
        ruling("2020-04-17", "You may move counters from any number of other creatures you control, not just from one.")
        ruling("2020-04-17", "If Slippery Bogbonder's triggered ability puts a hexproof counter on a creature an opponent controls, you can still move counters onto that creature.")
    }
}
