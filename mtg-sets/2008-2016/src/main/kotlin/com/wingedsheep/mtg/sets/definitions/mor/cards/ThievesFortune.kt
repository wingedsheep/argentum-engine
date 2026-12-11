package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.ZonePlacement

/**
 * Thieves' Fortune
 * {2}{U}
 * Kindred Instant — Rogue
 * Prowl {U} (You may cast this for its prowl cost if you dealt combat damage to a player this turn with a Rogue.)
 * Look at the top four cards of your library. Put one of them into your hand and the rest on the bottom of your library in any order.
 */
val ThievesFortune = card("Thieves' Fortune") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Kindred Instant — Rogue"
    oracleText = "Prowl {U} (You may cast this for its prowl cost if you dealt combat damage to a player this turn with a Rogue.)\n" +
        "Look at the top four cards of your library. Put one of them into your hand and the rest on the bottom of your library in any order."

    keywordAbility(KeywordAbility.prowl("{U}"))

    spell {
        effect = Patterns.Library.lookAtTopAndKeep(
            count = 4,
            keepCount = 1,
            keepDestination = CardDestination.ToZone(Zone.HAND),
            restDestination = CardDestination.ToZone(Zone.LIBRARY, placement = ZonePlacement.Bottom),
            restOrder = CardOrder.ControllerChooses
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "54"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/8/1/8175ec81-f4e2-45d2-a9d8-e8855e17ff4a.jpg?1783942795"
        ruling("2024-06-07", "This cards was originally printed with the \"tribal\" card type. That card type has been replaced with \"kindred\". This change does not affect the gameplay function of this card.")
    }
}
