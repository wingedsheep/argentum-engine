package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.modular
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ArcboundShikari = card("Arcbound Shikari") {
    manaCost = "{1}{R}{W}"
    colorIdentity = "RW"
    typeLine = "Artifact Creature — Cat Soldier"
    power = 0
    toughness = 0
    oracleText = "First strike\n" +
        "When this creature enters, put a +1/+1 counter on each other artifact creature you control.\n" +
        "Modular 2 (This creature enters with two +1/+1 counters on it. When it dies, you may put its +1/+1 counters on target artifact creature.)"

    keywords(Keyword.FIRST_STRIKE)
    modular(2)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.ArtifactCreature.youControl(), excludeSelf = true),
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "184"
        artist = "Campbell White"
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8d54c510-19bf-4da4-a51b-1caadf960654.jpg?1783926820"
    }
}
