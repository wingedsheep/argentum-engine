package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ChancellorGorkon = card("Chancellor Gorkon") {
    manaCost = "{3}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Legendary Creature — Klingon Noble"
    power = 5
    toughness = 3
    oracleText = "Vigilance\n" +
        "When Chancellor Gorkon dies, exile up to two target creatures."

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachTargetOf(targets(TargetFilter.Creature, count = 2, optional = true),
            Effects.Exile(EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "86"
        artist = "Chris Rallis"
        flavorText = "\"I offer a toast. The undiscovered country . . . the future.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a021b9d-9500-48a0-8d38-92f175340eb6.jpg?1793197402"
    }
}
