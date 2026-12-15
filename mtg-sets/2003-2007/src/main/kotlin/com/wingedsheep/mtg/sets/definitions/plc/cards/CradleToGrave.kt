package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Cradle to Grave
 * {1}{B}
 * Instant
 * Destroy target nonblack creature that entered this turn.
 *
 * "Entered this turn" is `enteredThisTurn()` — under any player's control, the same target
 * shape as Drannith Ruins; it is rechecked on resolution, so a creature that blinked out and
 * back is a new object and no longer the target.
 */
val CradleToGrave = card("Cradle to Grave") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Destroy target nonblack creature that entered this turn."

    spell {
        val t = target(TargetFilter(GameObjectFilter.Creature.notColor(Color.BLACK).enteredThisTurn()))
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "67"
        artist = "Dave Kendall"
        flavorText = "\"As the fell soil's appetite grows, it gulps down passersby upon their first footfall.\"\n" +
            "—Ezrith, druid of the Dark Hours"
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3ec275cf-bb4e-4de0-9184-4d53dd87dad3.jpg?1783943156"
    }
}
