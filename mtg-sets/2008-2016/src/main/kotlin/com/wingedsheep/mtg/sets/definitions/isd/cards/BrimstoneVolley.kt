package com.wingedsheep.mtg.sets.definitions.isd.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Brimstone Volley
 * {2}{R}
 * Instant
 * Brimstone Volley deals 3 damage to any target.
 * Morbid — Brimstone Volley deals 5 damage instead if a creature died this turn.
 *
 * Morbid is checked as the spell resolves.
 */
val BrimstoneVolley = card("Brimstone Volley") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Brimstone Volley deals 3 damage to any target.\nMorbid — Brimstone Volley deals 5 damage instead if a creature died this turn."
    spell {
        val t = target(Targets.Any)
        effect = Effects.If(
            condition = Conditions.CreatureDiedThisTurn,
            then = Effects.DealDamage(5, t),
            otherwise = Effects.DealDamage(3, t)
        )
    }
    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "132"
        artist = "Eytan Zana"
        imageUri = "https://cards.scryfall.io/normal/front/6/9/6960f2da-6b84-4680-8ab2-f0567a5d1b0a.jpg?1783940943"
    }
}
