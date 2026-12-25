package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Symbiosis = card("Symbiosis") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Two target creatures each get +2/+2 until end of turn."

    spell {
        val chosen = targets(TargetFilter.Creature, count = 2)
        effect = Effects.ForEachTargetOf(chosen, Effects.ModifyStats(2, 2, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "275"
        artist = "Jeff Miracola"
        flavorText = "Although the elves of Argoth always considered them a nuisance, the pixies made fine allies during the war against the machines."
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5d35e2c5-1871-4749-aefa-4a7a69645c03.jpg?1783946311"
    }
}
