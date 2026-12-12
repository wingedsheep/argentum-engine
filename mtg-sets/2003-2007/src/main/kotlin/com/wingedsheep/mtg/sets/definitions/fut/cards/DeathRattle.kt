package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Death Rattle
 * {5}{B}
 * Instant
 *
 * Delve (Each card you exile from your graveyard while casting this spell pays for {1}.)
 * Destroy target nongreen creature. It can't be regenerated.
 */
val DeathRattle = card("Death Rattle") {
    manaCost = "{5}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Delve (Each card you exile from your graveyard while casting this spell pays for {1}.)\n" +
        "Destroy target nongreen creature. It can't be regenerated."

    keywords(Keyword.DELVE)

    spell {
        val t = target(TargetFilter.Creature.notColor(Color.GREEN))
        effect = Effects.Destroy(t, noRegenerate = true)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "82"
        artist = "Vance Kovacs"
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8cddafc8-57d6-456e-af58-4b7f45e195d5.jpg"
    }
}
