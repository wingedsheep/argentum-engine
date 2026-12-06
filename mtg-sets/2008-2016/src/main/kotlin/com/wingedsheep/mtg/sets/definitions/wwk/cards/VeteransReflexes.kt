package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Veteran's Reflexes
 * {W}
 * Instant
 * Target creature gets +1/+1 until end of turn. Untap that creature.
 */
val VeteransReflexes = card("Veteran's Reflexes") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Target creature gets +1/+1 until end of turn. Untap that creature."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(1, 1, creature) then Effects.Untap(creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "23"
        artist = "Scott Chou"
        flavorText = "\"Assume everything wants to kill you. At the very least, assume everything wants what's in your pack.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/8/783f220b-f860-4ebb-a424-22598bdd6fae.jpg"
    }
}
