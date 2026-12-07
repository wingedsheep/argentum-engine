package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Double Negative — Alara Reborn #87 (canonical printing)
 * {U}{U}{R} · Instant
 *
 * Counter up to two target spells.
 *
 * "Up to two" is an optional two-slot target declaration; [Effects.ForEachTarget] re-scopes the
 * chosen targets one at a time, so the plain single-target counter runs once per chosen spell.
 */
val DoubleNegative = card("Double Negative") {
    manaCost = "{U}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Instant"
    oracleText = "Counter up to two target spells."

    spell {
        targets(TargetFilter.SpellOnStack, count = 2, optional = true)
        effect = Effects.ForEachTarget(Effects.CounterSpell())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "87"
        artist = "Paolo Parente"
        flavorText = "They feared each other for their differences but were absolutely terrified at their similarities."
        imageUri = "https://cards.scryfall.io/normal/front/2/c/2c7e3c58-3cda-4891-8b3d-33bb21568cf5.jpg?1783942422"
    }
}
