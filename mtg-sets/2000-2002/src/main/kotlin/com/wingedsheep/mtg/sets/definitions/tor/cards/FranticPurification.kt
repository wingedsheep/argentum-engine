package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.madness
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Frantic Purification — Torment #6
 * {2}{W} · Instant
 *
 * Destroy target enchantment.
 * Madness {W}
 */
val FranticPurification = card("Frantic Purification") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Destroy target enchantment.\n" +
        "Madness {W} (If you discard this card, discard it into exile. When you do, cast it for " +
        "its madness cost or put it into your graveyard.)"

    spell {
        val enchantment = target(TargetFilter.Enchantment)
        effect = Effects.Destroy(enchantment)
    }

    madness("{W}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "6"
        artist = "Mark Brill"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/04f156d1-2655-42aa-a785-d8eb15cb5422.jpg?1783945169"
    }
}
