package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter


/**
 * Accelerate
 * {1}{R}
 * Instant
 * Target creature gains haste until end of turn.
 * Draw a card.
 */
val Accelerate = card("Accelerate") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Target creature gains haste until end of turn.\nDraw a card."
    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.HASTE, t) then Effects.DrawCards(1)
    }
    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "90"
        artist = "Gary Ruddell"
        flavorText = "\"I've seen lightning move slower.\"\n—Nomad sentry"
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6a28dd88-db90-4f02-8aa9-39051d2c4763.jpg"
    }
}
