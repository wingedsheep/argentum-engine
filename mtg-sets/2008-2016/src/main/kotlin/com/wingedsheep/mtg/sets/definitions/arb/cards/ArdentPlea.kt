package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Ardent Plea — Alara Reborn #1 (canonical printing)
 * {1}{W}{U} · Enchantment
 *
 * Exalted
 * Cascade
 *
 * Exalted is engine-handled from the keyword (as on `arb/cards/EthercasteKnight.kt`); cascade is
 * the `Triggers.self.isCast()` trigger feeding [Effects.Cascade] (as on `arb/cards/CapturedSunlight.kt`).
 */
val ArdentPlea = card("Ardent Plea") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Enchantment"
    oracleText = "Exalted (Whenever a creature you control attacks alone, that creature gets +1/+1 until " +
        "end of turn.)\n" +
        "Cascade (When you cast this spell, exile cards from the top of your library until you " +
        "exile a nonland card that costs less. You may cast it without paying its mana cost. Put " +
        "the exiled cards on the bottom in a random order.)"

    keywords(Keyword.EXALTED, Keyword.CASCADE)

    // Cascade — the cast trigger the keyword abbreviates.
    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.Cascade
        description = "Cascade"
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "1"
        artist = "Chippy"
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9d521737-ee07-4387-bc07-5ced53db374d.jpg?1783942443"
    }
}
