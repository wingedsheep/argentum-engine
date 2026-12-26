package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Extruder = card("Extruder") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Juggernaut"
    power = 4
    toughness = 3
    oracleText = "Echo {4} (At the beginning of your upkeep, if this came under your control since the beginning of " +
        "your last upkeep, sacrifice it unless you pay its echo cost.)\n" +
        "Sacrifice an artifact: Put a +1/+1 counter on target creature."

    echo(ManaCost.parse("{4}"))

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Artifact)
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "130"
        artist = "Mark Tedin"
        flavorText = "As the invasion drew closer, Urza's means began to resemble Phyrexia's end."
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2fc2f0d0-273d-428f-9a8a-c582f4d16394.jpg?1783946057"
        ruling("2021-06-18", "Extruder can be the target of its own activated ability, and you can sacrifice Extruder to pay for that activation. This won't accomplish much, but it does allow you to sacrifice Extruder if you want to.")
        ruling("2021-06-18", "Paying for echo is always optional. When the echo triggered ability resolves, if you can't pay the echo cost or choose not to, you sacrifice that permanent.")
        ruling("2021-06-18", "Your permanent's echo ability will trigger at the beginning of your upkeep if it entered the battlefield since the beginning of your last upkeep, or if you gained control of it since the beginning of your last upkeep.")
    }
}
