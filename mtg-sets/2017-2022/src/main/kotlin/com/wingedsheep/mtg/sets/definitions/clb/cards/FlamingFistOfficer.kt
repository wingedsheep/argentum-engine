package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FlamingFistOfficer = card("Flaming Fist Officer") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Gnome Soldier"
    power = 2
    toughness = 2
    oracleText = "Whenever another creature you control leaves the battlefield, put a +1/+1 counter on this creature."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl()).leaves()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "19"
        artist = "Darek Zabrocki"
        flavorText = "\"Get the remaining citizens to safety! These miscreants have an appointment with my spear.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/8/98722a04-0674-4083-b6f5-51bb88a99814.jpg?1783922815"
    }
}
