package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RavenousVampire = card("Ravenous Vampire") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "At the beginning of your upkeep, you may sacrifice a nonartifact creature. If you do, put a +1/+1 " +
        "counter on this creature. If you don't, tap this creature."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.MayPay(
            cost = Effects.SacrificeOwn(GameObjectFilter.Creature.nonartifact()),
            then = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self),
            otherwise = Effects.Tap(EffectTarget.Self)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "136"
        artist = "John Bolton"
        flavorText = "Eternal life brings eternal hunger."
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5ee67033-7f0f-49b4-8472-3bc4fbb8ffe1.jpg?1783947089"
    }
}
