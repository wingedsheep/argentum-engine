package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WallOfResistance = card("Wall of Resistance") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Wall"
    power = 0
    toughness = 3
    oracleText = "Defender (This creature can't attack.)\n" +
        "Flying\n" +
        "At the beginning of each end step, if this creature was dealt damage this turn, put a +0/+1 " +
        "counter on it."

    keywords(Keyword.DEFENDER, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.SourceMatches(GameObjectFilter.Any.wasDealtDamageThisTurn())
        effect = Effects.AddCounters(CounterType.PLUS_ZERO_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "46"
        artist = "Harold McNeill"
        flavorText = "Telim'Tor could no longer recall the exact number of assaults—but his troops could."
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fd25787d-b90c-4b25-8259-1ac41d4dcd15.jpg?1783947115"
        ruling("2004-10-04", "It gets only one counter a turn, not one per point of damage.")
    }
}
