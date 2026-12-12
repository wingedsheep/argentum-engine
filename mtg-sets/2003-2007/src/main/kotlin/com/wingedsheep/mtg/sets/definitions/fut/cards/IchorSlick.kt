package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.madness
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Ichor Slick
 * {2}{B}
 * Sorcery
 *
 * Target creature gets -3/-3 until end of turn.
 * Cycling {2} ({2}, Discard this card: Draw a card.)
 * Madness {3}{B} (If you discard this card, discard it into exile. When you do, cast it for its madness cost or put it into your graveyard.)
 */
val IchorSlick = card("Ichor Slick") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target creature gets -3/-3 until end of turn.\n" +
        "Cycling {2} ({2}, Discard this card: Draw a card.)\n" +
        "Madness {3}{B} (If you discard this card, discard it into exile. When you do, cast it for its madness cost or put it into your graveyard.)"

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(-3, -3, t)
    }

    keywordAbility(KeywordAbility.cycling("{2}"))

    madness("{3}{B}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "68"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/3/4/34603c3e-1078-48ca-9350-7d90c290b721.jpg"
    }
}
