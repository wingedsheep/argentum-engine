package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Fuel for the Cause
 * {2}{U}{U}
 * Instant
 * Counter target spell, then proliferate.
 */
val FuelForTheCause = card("Fuel for the Cause") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell, then proliferate. (Choose any number of permanents and/or players, " +
        "then give each another counter of each kind already there.)"

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterSpell() then Effects.Proliferate()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "25"
        artist = "Steven Belledin"
        flavorText = "\"Your ideas will be discarded and your will repurposed.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/1/4126e0e5-9b23-496f-8a09-7a35499f9a09.jpg"
    }
}
