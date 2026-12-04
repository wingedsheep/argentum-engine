package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Venerated Teacher
 * {2}{U}
 * Creature — Human Wizard
 * 2/2
 *
 * When this creature enters, put two level counters on each creature you control with level up.
 */
val VeneratedTeacher = card("Venerated Teacher") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    oracleText = "When this creature enters, put two level counters on each creature you control with level up."
    power = 2
    toughness = 2

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.withKeyword(Keyword.LEVEL_UP).youControl()),
            Effects.AddCounters(CounterType.LEVEL, 2, EffectTarget.IterationEntity),
        )
        description = "When this creature enters, put two level counters on each creature you control with level up."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "93"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9ec4d902-8841-4f37-9b07-9e8d0f671071.jpg?1783941991"
    }
}
