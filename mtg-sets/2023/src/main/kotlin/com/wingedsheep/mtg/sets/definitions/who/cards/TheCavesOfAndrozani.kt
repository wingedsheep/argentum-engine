package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheCavesOfAndrozani = card("The Caves of Androzani") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after IV.)\n" +
        "I — Put two stun counters on each of up to two target tapped creatures.\n" +
        "II, III — For each non-Saga permanent, choose a counter on it. You may put an additional counter " +
        "of that kind on that permanent.\n" +
        "IV — Search your library for a Doctor card, reveal it, put it into your hand, then shuffle."

    sagaChapter(1) {
        targets(TargetFilter(GameObjectFilter.Creature.tapped()), count = 2, minCount = 0)
        effect = Effects.ForEachTarget(Effects.AddCounters(CounterType.STUN, 2, EffectTarget.ContextTarget(0)))
    }

    sagaChapter(2) {
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Permanent.notSubtype(Subtype("Saga")).withAnyCounter()), Effects.May(Effects.AddCountersOfChosenKind(EffectTarget.IterationEntity)))
    }

    sagaChapter(3) {
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Permanent.notSubtype(Subtype("Saga")).withAnyCounter()), Effects.May(Effects.AddCountersOfChosenKind(EffectTarget.IterationEntity)))
    }

    sagaChapter(4) {
        effect = Patterns.Library.searchLibrary(GameObjectFilter.Any.withSubtype("Doctor"), reveal = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Néstor Ossandón Leal"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7b260c0a-b9dc-4a4f-83ee-5a7fbd9b3f67.jpg?1783914682"
        ruling("2023-10-13", "The last ability of the Caves of Androzani can find any card with the Doctor creature type, not cards with the word \"Doctor\" in the name.")
    }
}
