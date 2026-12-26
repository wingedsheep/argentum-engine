package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StandTogether = card("Stand Together") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Put two +1/+1 counters on target creature and two +1/+1 counters on another target creature."

    spell {
        val creatures = targets(TargetFilter.Creature, 2)
        effect = Effects.ForEachTargetOf(
            creatures,
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "84"
        artist = "Luca Zontini"
        flavorText = "Strange times make for strange allies."
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0d60c590-fb9d-433a-8e5f-2b1aff4efd29.jpg?1783944434"
    }
}
