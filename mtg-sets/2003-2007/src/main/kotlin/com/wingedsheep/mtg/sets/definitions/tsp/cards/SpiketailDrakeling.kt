package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Spiketail Drakeling
 * {1}{U}{U}
 * Creature — Drake
 * 2/2
 * Flying
 * Sacrifice this creature: Counter target spell unless its controller pays {2}.
 */
val SpiketailDrakeling = card("Spiketail Drakeling") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Drake"
    power = 2
    toughness = 2
    oracleText = "Flying\nSacrifice this creature: Counter target spell unless its controller pays {2}."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.SacrificeSelf
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterUnlessPays("{2}")
        description = "Sacrifice this creature: Counter target spell unless its controller pays {2}."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "80"
        artist = "Dave Dorman"
        flavorText = "Drakelings fish with their tails, angling to snare succulent thoughts and memories on their psychic hooks."
        imageUri = "https://cards.scryfall.io/normal/front/c/7/c752a0b9-cc87-4c3e-a1e8-0162715e011a.jpg"
    }
}
