package com.wingedsheep.mtg.sets.definitions.nec.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ChishiroTheShatteredBlade = card("Chishiro, the Shattered Blade") {
    manaCost = "{2}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Snake Samurai"
    power = 4
    toughness = 4
    oracleText = "Whenever an Aura or Equipment you control enters, create a 2/2 red Spirit creature token with " +
        "menace.\n" +
        "At the beginning of your end step, put a +1/+1 counter on each modified creature you control. " +
        "(Equipment, Auras you control, and counters are modifications.)"

    triggeredAbility {
        trigger = Triggers.a((GameObjectFilter.Any.withSubtype("Aura") or GameObjectFilter.Any.withSubtype("Equipment")).youControl()).enters()
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            creatureTypes = setOf("Spirit"),
            colors = setOf(Color.RED),
            keywords = setOf(Keyword.MENACE),
            imageUri = "https://cards.scryfall.io/normal/front/c/2/c20e427c-efa5-476c-aa33-e3149648d207.jpg?1783923714"
        )
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.youControl().withStatePredicate(StatePredicate.IsModified)),
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "1"
        artist = "Lius Lasahido"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bffa36ac-137d-481c-b1b7-76a88ef15d54.jpg?1783924001"
        ruling("2022-02-18", "A creature that is equipped is considered modified no matter who controls the Equipment that's attached to it.")
        ruling("2022-02-18", "A creature with a counter on it is considered modified no matter what kind of counter it is or which player put it on that creature.")
        ruling("2022-02-18", "An Aura controlled by an opponent does not cause a creature you control to be modified.")
    }
}
