package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Agony Warp — Shards of Alara #153 (canonical printing)
 * {U}{B} · Instant
 *
 * Target creature gets -3/-0 until end of turn.
 * Target creature gets -0/-3 until end of turn.
 *
 * Two independent target requirements with no [com.wingedsheep.sdk.scripting.targets.TargetOther]
 * wrapper (same shape as Martial Glory): separate instances of the word "target" may pick the same
 * creature, which then gets -3/-3.
 */
val AgonyWarp = card("Agony Warp") {
    manaCost = "{U}{B}"
    colorIdentity = "UB"
    typeLine = "Instant"
    oracleText = "Target creature gets -3/-0 until end of turn.\nTarget creature gets -0/-3 until end of turn."

    spell {
        val weakened = target(TargetFilter.Creature)
        val withered = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(-3, 0, weakened) then Effects.ModifyStats(0, -3, withered)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "153"
        artist = "Dave Allsop"
        flavorText = "Life's circle has become inverted in Grixis. The same energy is endlessly recycled " +
            "and becomes more stagnant with each pass."
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e246294f-7614-48e9-a655-647faf0bf697.jpg?1783942548"
    }
}
