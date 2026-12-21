package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Bewilder — Time Spiral #49
 * {2}{U} · Instant · Common
 *
 * Target creature gets -3/-0 until end of turn.
 * Draw a card.
 *
 * Dizzy Spell's shrink followed by a cantrip. With its only target illegal the spell doesn't
 * resolve, so no card is drawn.
 */
val Bewilder = card("Bewilder") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Target creature gets -3/-0 until end of turn.\nDraw a card."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(-3, 0, creature) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "49"
        artist = "Ralph Horsley"
        flavorText = "\"Teferi snapped his fingers, and the viashino started clucking like a chicken. " +
            "Silly, yes, but exactly the thing we needed to break the stifling tension.\"\n" +
            "—Jhoira, master artificer"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7be63098-6446-4e64-85b0-9af914f5e075.jpg?1783943248"
        ruling(
            "2021-03-19",
            "If the target creature is an illegal target by the time Bewilder tries to resolve, the spell " +
                "doesn't resolve. You don't draw a card."
        )
    }
}
