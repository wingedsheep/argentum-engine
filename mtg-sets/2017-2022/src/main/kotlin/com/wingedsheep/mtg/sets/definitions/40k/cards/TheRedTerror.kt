package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheRedTerror = card("The Red Terror") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Tyranid"
    power = 4
    toughness = 3
    oracleText = "Advanced Species — Whenever a red source you control deals damage to one or more permanents " +
        "and/or players, put a +1/+1 counter on The Red Terror."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Any.youControl().withColor(Color.RED)).dealsDamage(batch = true)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "83"
        artist = "Bryan Sola"
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1d16f75d-988d-4417-9a5e-549b785f9dc4.jpg?1783920885"
    }
}
