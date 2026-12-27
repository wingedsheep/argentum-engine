package com.wingedsheep.mtg.sets.definitions.tmc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LeosGuidance = card("Leo's Guidance") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Put a +1/+1 counter on each of up to three target creatures. Untap them."

    spell {
        val group = targets(TargetFilter.Creature, count = 3, optional = true)
        effect = Effects.ForEachTargetOf(group,
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity) then Effects.Untap(EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "102"
        artist = "Eilene Cherie"
        flavorText = "Leonardo may have been a goody two-toes and the butt of every joke, but he was also the one they turned to when it was time to put the jokes away."
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a9498b8c-cb1c-46e2-a0b0-6c53d27d0bc9.jpg?1783904141"
    }
}
