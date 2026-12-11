package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.PreventionDirection
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter

/**
 * Luminesce
 * {W}
 * Instant
 *
 * Prevent all damage that black sources and red sources would deal this turn.
 *
 * A source-side shield like Ethereal Haze: [PreventionDirection.FromTarget] with a
 * [PreventionSourceFilter.Matching] over black-or-red objects, re-read whenever damage would be
 * dealt, so sources that become black or red (or enter) later this turn are covered too.
 */
val Luminesce = card("Luminesce") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Prevent all damage that black sources and red sources would deal this turn."

    spell {
        effect = Effects.PreventDamage(
            direction = PreventionDirection.FromTarget,
            sources = PreventionSourceFilter.Matching(
                GameObjectFilter.Any.withAnyColor(Color.BLACK, Color.RED)
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "14"
        artist = "Daren Bader"
        flavorText = "\"The White Shield is not the burnished metal you lash to your forearm but the conviction that burns in your chest.\"\n—Lucilde Fiksdotter, leader of the Order of the White Shield"
        imageUri = "https://cards.scryfall.io/normal/front/3/8/38e8fe10-a4b7-4504-849f-a5c8379e587d.jpg?1783943368"
    }
}
