package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ImperialCosmographer = card("Imperial Cosmographer") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Kree Scientist"
    power = 2
    toughness = 3
    oracleText = "Vigilance\n" +
        "Whenever another creature you control leaves the battlefield without dying, put two +1/+1 " +
        "counters on this creature."

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl()).leaves(excludeTo = Zone.GRAVEYARD)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "624"
        artist = "Nino Is"
        flavorText = "\"The Supreme Intelligence guides our empire. It requires a constant infusion of knowledge.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/6/76cfd45f-62c4-4832-aae2-3f02d1dea38a.jpg?1783903073"
    }
}
