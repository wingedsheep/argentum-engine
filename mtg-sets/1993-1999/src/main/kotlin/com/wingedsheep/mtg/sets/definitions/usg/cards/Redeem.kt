package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Redeem = card("Redeem") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Prevent all damage that would be dealt this turn to up to two target creatures."

    spell {
        val chosen = targets(TargetFilter.Creature, count = 2, optional = true)
        effect = Effects.ForEachTargetOf(chosen, Effects.PreventDamage(target = EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "33"
        artist = "D. Alexander Gregory"
        flavorText = "\"That they are saved from death is immaterial. What is important is that they know the source of their benefaction.\"\n—Radiant, archangel"
        imageUri = "https://cards.scryfall.io/normal/front/0/5/05a7756d-df25-4969-96ad-b006df09788b.jpg?1783946371"
    }
}
