package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Consign to Dream — Shadowmoor #32
 * {2}{U} · Instant
 *
 * Return target permanent to its owner's hand. If that permanent is red or green, put it on top of
 * its owner's library instead.
 *
 * Lightning Dart's resolution-time colour check on the target, choosing between the bounce and the
 * put-on-top destination.
 */
val ConsignToDream = card("Consign to Dream") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Return target permanent to its owner's hand. If that permanent is red or green, " +
        "put it on top of its owner's library instead."

    spell {
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.If(
            condition = Conditions.TargetMatchesFilter(
                Filters.Permanent.withAnyColor(Color.RED, Color.GREEN),
                permanent
            ),
            then = Effects.PutOnTopOfLibrary(permanent),
            otherwise = Effects.ReturnToHand(permanent)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "32"
        artist = "Richard Kane Ferguson"
        flavorText = "\"Dreams are fleeting. Reality even more so.\"\n—Oona, queen of the fae"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e866d86-5bfa-473d-be17-d8f4aea70ddb.jpg?1783942762"
    }
}
