package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Rune Snag
 * {1}{U}
 * Instant
 * Counter target spell unless its controller pays {2} plus an additional {2} for each card named
 * Rune Snag in each graveyard.
 */
val RuneSnag = card("Rune Snag") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell unless its controller pays {2} plus an additional {2} for each card named " +
        "Rune Snag in each graveyard."

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterUnlessDynamicPays(
            2 + DynamicAmounts.count(
                Player.Each, Zone.GRAVEYARD, GameObjectFilter.Any.named("Rune Snag")
            ) * 2
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "46"
        artist = "Dave Dorman"
        flavorText = "\"Concentration is key. Without it, a mage conjures nothing but a splitting headache.\"\n—Zur the Enchanter"
        imageUri = "https://cards.scryfall.io/normal/front/4/5/45b6cadf-1974-47c8-98d8-ba413486c3b5.jpg?1783943355"
    }
}
