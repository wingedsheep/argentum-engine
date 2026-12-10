package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Latchkey Faerie
 * {3}{U}
 * Creature — Faerie Rogue
 * 3/1
 * Flying
 * Prowl {2}{U} (You may cast this for its prowl cost if you dealt combat damage to a player this turn with a Faerie or Rogue.)
 * When this creature enters, if its prowl cost was paid, draw a card.
 *
 * The enters trigger's intervening "if" reads [Conditions.ProwlCostWasPaid], the flag the engine
 * stamps on the permanent when it was cast for its prowl cost (CR 702.76a).
 */
val LatchkeyFaerie = card("Latchkey Faerie") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Faerie Rogue"
    power = 3
    toughness = 1
    oracleText = "Flying\n" +
        "Prowl {2}{U} (You may cast this for its prowl cost if you dealt combat damage to a player this turn with a Faerie or Rogue.)\n" +
        "When this creature enters, if its prowl cost was paid, draw a card."

    keywords(Keyword.FLYING)
    keywordAbility(KeywordAbility.prowl("{2}{U}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.ProwlCostWasPaid
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "39"
        artist = "Warren Mahy"
        imageUri = "https://cards.scryfall.io/normal/front/e/f/ef32d51e-1ec0-46aa-b240-e28a1fb64d73.jpg?1783942798"
    }
}
