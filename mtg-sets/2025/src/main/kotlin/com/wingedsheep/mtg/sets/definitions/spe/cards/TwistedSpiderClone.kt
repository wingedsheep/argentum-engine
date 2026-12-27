package com.wingedsheep.mtg.sets.definitions.spe.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TwistedSpiderClone = card("Twisted Spider-Clone") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spider Human"
    power = 4
    toughness = 4
    oracleText = "When this creature enters, put a +1/+1 counter on each creature you control with a +1/+1 counter on it."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.youControl().withCounter(CounterType.PLUS_ONE_PLUS_ONE)),
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "19"
        artist = "Kevin Sidharta"
        flavorText = "\"Glurp!\"\n—Shift, clone of Spider-Man"
        imageUri = "https://cards.scryfall.io/normal/front/a/5/a5dbd3de-4ddd-4243-904d-0cedb4545729.jpg?1783905369"
    }
}
