package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Double Cleave
 * {1}{R/W}
 * Instant
 * Target creature gains double strike until end of turn.
 */
val DoubleCleave = card("Double Cleave") {
    manaCost = "{1}{R/W}"
    colorIdentity = "RW"
    typeLine = "Instant"
    oracleText = "Target creature gains double strike until end of turn. " +
        "(It deals both first-strike and regular combat damage.)"

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.DOUBLE_STRIKE, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "135"
        artist = "rk post"
        flavorText = "\"When in doubt, kill 'em twice.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/c/2c7ac70a-6484-4b1f-8948-4646a380ed20.jpg"
    }
}
