package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Offering to Asha
 * {2}{W}{U}
 * Instant
 * Counter target spell unless its controller pays {4}. You gain 4 life.
 *
 * The life gain isn't contingent on the counter: it happens whether or not the tax is paid.
 */
val OfferingToAsha = card("Offering to Asha") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "UW"
    typeLine = "Instant"
    oracleText = "Counter target spell unless its controller pays {4}. You gain 4 life."

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterUnlessPays("{4}") then Effects.GainLife(4)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "9"
        artist = "Daarken"
        flavorText = "\"His body belongs to Bant now. His soul? I honestly don't know. I expect it belongs to " +
            "the angels.\"\n—Rafiq of the Many"
        imageUri = "https://cards.scryfall.io/normal/front/2/6/260fe443-ca03-42b1-bcee-86e5173c1aaf.jpg"
    }
}
