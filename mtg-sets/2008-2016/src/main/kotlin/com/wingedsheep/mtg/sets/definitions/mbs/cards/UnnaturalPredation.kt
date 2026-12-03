package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Unnatural Predation
 * {G}
 * Instant
 * Target creature gets +1/+1 and gains trample until end of turn.
 */
val UnnaturalPredation = card("Unnatural Predation") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Target creature gets +1/+1 and gains trample until end of turn."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(1, 1, t) then Effects.GrantKeyword(Keyword.TRAMPLE, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "93"
        artist = "Shelly Wan"
        flavorText = "\"Domination by the strongest—that is all that matters in the Tangle now.\"\n—Vorinclex, Voice of Hunger"
        imageUri = "https://cards.scryfall.io/normal/front/2/7/2798fdff-0b39-41b6-b0ec-c4f449ca3314.jpg?1783941373"
    }
}
