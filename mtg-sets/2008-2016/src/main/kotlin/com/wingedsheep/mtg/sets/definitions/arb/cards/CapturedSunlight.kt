package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Captured Sunlight
 * {2}{G}{W}
 * Sorcery
 * Cascade
 * You gain 4 life.
 *
 * [Keyword.CASCADE] is display-only; the cascade itself is the `Triggers.self.isCast()` trigger
 * feeding [Effects.Cascade] — the same shape as `arb/cards/BituminousBlast.kt`.
 */
val CapturedSunlight = card("Captured Sunlight") {
    manaCost = "{2}{G}{W}"
    colorIdentity = "GW"
    typeLine = "Sorcery"
    oracleText = "Cascade (When you cast this spell, exile cards from the top of your library until you " +
        "exile a nonland card that costs less. You may cast it without paying its mana cost. Put " +
        "the exiled cards on the bottom in a random order.)\n" +
        "You gain 4 life."

    keywords(Keyword.CASCADE)

    // Cascade — the cast trigger the keyword abbreviates.
    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.Cascade
        description = "Cascade"
    }

    spell {
        effect = Effects.GainLife(4)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "66"
        artist = "Nils Hamm"
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fcafc9eb-efa3-4f6c-a2ca-aec8692fddc1.jpg"
    }
}
