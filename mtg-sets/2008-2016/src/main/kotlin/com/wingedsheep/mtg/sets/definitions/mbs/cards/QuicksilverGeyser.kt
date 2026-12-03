package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Quicksilver Geyser
 * {4}{U}
 * Instant
 * Return up to two target nonland permanents to their owners' hands.
 *
 * One optional two-slot requirement; the bounce runs once per chosen target, so one target
 * becoming illegal doesn't stop the other from returning.
 */
val QuicksilverGeyser = card("Quicksilver Geyser") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Return up to two target nonland permanents to their owners' hands."

    spell {
        targets(TargetFilter.NonlandPermanent, count = 2, optional = true)
        effect = Effects.ForEachTarget(Effects.ReturnToHand(EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "30"
        artist = "Erica Yang"
        flavorText = "\"Phyrexians are tenacious. That's not the same thing as clever.\"\n—Tezzeret"
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fb209cf5-ac7b-4521-b488-ef72451e3a25.jpg"
    }
}
