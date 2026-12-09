package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Unmake
 * {W/B}{W/B}{W/B}
 * Instant
 * Exile target creature.
 */
val Unmake = card("Unmake") {
    manaCost = "{W/B}{W/B}{W/B}"
    colorIdentity = "WB"
    typeLine = "Instant"
    oracleText = "Exile target creature."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.Exile(creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "96"
        artist = "Steven Belledin"
        flavorText = "A gwyllion's favorite trap is the vanity mirror. A bewitched piece of glass traps " +
            "the looker's soul and does away with the body."
        imageUri = "https://cards.scryfall.io/normal/front/3/3/338f7852-9f69-4406-b6ad-93a2574296f7.jpg"
    }
}
