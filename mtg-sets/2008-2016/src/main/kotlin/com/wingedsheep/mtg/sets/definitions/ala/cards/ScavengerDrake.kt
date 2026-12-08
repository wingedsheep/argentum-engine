package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Scavenger Drake
 * {3}{B}
 * Creature — Drake
 * 1/1
 * Flying
 * Whenever another creature dies, you may put a +1/+1 counter on this creature.
 */
val ScavengerDrake = card("Scavenger Drake") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Drake"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "Whenever another creature dies, you may put a +1/+1 counter on this creature."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature).dies()
        effect = Effects.May(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "85"
        artist = "Trevor Claxton"
        flavorText = "Dragons consider drakes to be mockeries of their perfection, destroying them on sight."
        imageUri = "https://cards.scryfall.io/normal/front/3/0/30b7806f-c28f-40d4-b79e-f5a7725db298.jpg?1783942564"
    }
}
