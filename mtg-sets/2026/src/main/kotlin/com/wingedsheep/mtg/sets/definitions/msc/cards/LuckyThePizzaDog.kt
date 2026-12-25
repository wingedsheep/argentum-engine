package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LuckyThePizzaDog = card("Lucky the Pizza Dog") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Dog"
    power = 2
    toughness = 2
    oracleText = "Whenever you cast a Cat, Dog, or Hero spell, create a Food token. (It's an artifact with \"{2}, " +
        "{T}, Sacrifice this token: You gain 3 life.\")\n" +
        "At the beginning of each end step, if you gained life this turn, put a +1/+1 counter on Lucky."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withSubtype("Cat") or GameObjectFilter.Any.withSubtype("Dog") or GameObjectFilter.Any.withSubtype("Hero"))
        effect = Effects.CreateFood()
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.YouGainedLifeThisTurn
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "726"
        artist = "Rudy Siswanto"
        flavorText = "\"Who's a good boy?\"\n—Hawkeye, Clint Barton"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5fc454a5-39af-421d-a494-727ac7b6115e.jpg?1783903037"
    }
}
