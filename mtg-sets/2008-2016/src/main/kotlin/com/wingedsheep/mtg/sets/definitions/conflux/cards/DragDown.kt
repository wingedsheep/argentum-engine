package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unaryMinus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Drag Down
 * {2}{B}
 * Instant
 * Domain — Target creature gets -1/-1 until end of turn for each basic land type among lands you control.
 *
 * Domain is an ability word with no rules meaning of its own; the count is [DynamicAmounts.domain].
 * [Effects.ModifyStats] with a dynamic amount locks the count in on resolution, as printed — the
 * -N/-N stays for the turn even if lands leave afterwards (same shape as Irradiate).
 */
val DragDown = card("Drag Down") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Domain — Target creature gets -1/-1 until end of turn for each basic land type among lands you control."

    spell {
        val t = target(TargetFilter.Creature)
        val negDomain = -DynamicAmounts.domain()
        effect = Effects.ModifyStats(negDomain, negDomain, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "42"
        artist = "Trevor Claxton"
        flavorText = "The barbarians of Jund believe the bottomless tar pits extend forever into other, darker worlds."
        imageUri = "https://cards.scryfall.io/normal/front/0/3/03eb2163-cce2-4d07-b7d7-9c70a41fa373.jpg?1783942485"
    }
}
