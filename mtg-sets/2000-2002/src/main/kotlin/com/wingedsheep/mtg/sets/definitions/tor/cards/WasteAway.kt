package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Waste Away — Torment #88
 * {4}{B} · Instant
 *
 * As an additional cost to cast this spell, discard a card.
 * Target creature gets -5/-5 until end of turn.
 */
val WasteAway = card("Waste Away") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "As an additional cost to cast this spell, discard a card.\n" +
        "Target creature gets -5/-5 until end of turn."

    additionalCost(Costs.additional.DiscardCards())

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(-5, -5, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "88"
        artist = "Alan Pollack"
        imageUri = "https://cards.scryfall.io/normal/front/7/8/78e859c2-3457-4c4c-9b1c-0db647dcf259.jpg?1783945151"
    }
}
