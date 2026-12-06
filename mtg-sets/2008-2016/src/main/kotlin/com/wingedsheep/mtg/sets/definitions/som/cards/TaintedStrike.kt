package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Tainted Strike
 * {B}
 * Instant
 *
 * Target creature gets +1/+0 and gains infect until end of turn.
 */
val TaintedStrike = card("Tainted Strike") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Target creature gets +1/+0 and gains infect until end of turn. (It deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)"

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(1, 0, creature) then Effects.GrantKeyword(Keyword.INFECT, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "80"
        artist = "James Ryman"
        flavorText = "\"Welcome to perfection.\"\n—Sheoldred, Whispering One"
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d0f82007-99f6-4c6c-8182-ee631c33531f.jpg?1783941727"
    }
}
