package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.forecast
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Spirit en-Dal
 * {2}{W}
 * Creature — Spirit
 * 2/1
 *
 * Shadow (This creature can block or be blocked by only creatures with shadow.)
 * Forecast — {1}{W}, Reveal this creature from your hand: Target creature gains shadow until end of
 * turn. (Activate only during your upkeep and only once each turn.)
 */
val SpiritEnDal = card("Spirit en-Dal") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 1
    oracleText = "Shadow (This creature can block or be blocked by only creatures with shadow.)\n" +
        "Forecast — {1}{W}, Reveal this creature from your hand: Target creature gains shadow until end of turn. " +
        "(Activate only during your upkeep and only once each turn.)"

    keywords(Keyword.SHADOW)

    forecast("{1}{W}") {
        effect = Effects.GrantKeyword(Keyword.SHADOW, target(TargetFilter.Creature))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "17"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ec0d6477-9c50-4196-a04f-da73b5a07e01.jpg?1783943126"
    }
}
