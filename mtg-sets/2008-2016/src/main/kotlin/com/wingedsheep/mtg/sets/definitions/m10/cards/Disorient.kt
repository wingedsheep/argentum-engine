package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Disorient
 * {3}{U}
 * Instant
 * Target creature gets -7/-0 until end of turn.
 */
val Disorient = card("Disorient") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Target creature gets -7/-0 until end of turn."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(-7, 0, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "48"
        artist = "John Matson"
        flavorText = "\"If it has a brain, even a primitive one, we can most surely scramble it.\"\n" +
            "—Garild, merfolk mage"
        imageUri = "https://cards.scryfall.io/normal/front/1/7/17965a3c-92b4-4f01-b076-e40c567eed33.jpg"
    }
}
