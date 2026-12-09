package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Cursecatcher
 * {U}
 * Creature — Merfolk Wizard
 * 1 / 1
 *
 * Sacrifice this creature: Counter target instant or sorcery spell unless its controller pays {1}.
 */
val Cursecatcher = card("Cursecatcher") {
    manaCost = "{U}"
    typeLine = "Creature — Merfolk Wizard"
    power = 1
    toughness = 1
    oracleText = "Sacrifice this creature: Counter target instant or sorcery spell unless its controller pays {1}."

    activatedAbility {
        cost = Costs.SacrificeSelf
        target(TargetFilter.InstantOrSorcerySpellOnStack)
        effect = Effects.CounterUnlessPays("{1}")
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "34"
        artist = "Warren Mahy"
        flavorText = "\"Of all the things that can be stolen, opportunity is the most valuable.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/0/20f2bfa5-bc30-46a4-b114-9d8c5b62e197.jpg"
    }
}
