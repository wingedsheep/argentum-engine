package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HopeAndGlory = card("Hope and Glory") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Untap two target creatures. Each of them gets +1/+1 until end of turn."

    spell {
        val chosen = targets(TargetFilter.Creature, 2)
        effect = Effects.ForEachTargetOf(chosen, Effects.Untap(EffectTarget.IterationEntity)) then
            Effects.ForEachTargetOf(chosen, Effects.ModifyStats(1, 1, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "9"
        artist = "Heather Hudson"
        flavorText = "\"Serra ruled by faith. I cannot afford that luxury.\"\n—Radiant, archangel"
        imageUri = "https://cards.scryfall.io/normal/front/7/c/7cc6478f-4ae5-4f26-baa9-b28e992f962e.jpg?1783946253"
        ruling("2004-10-04", "Must target two different creatures.")
    }
}
