package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Sonic Seizure — Torment #115
 * {R} · Instant
 *
 * As an additional cost to cast this spell, discard a card at random.
 * Sonic Seizure deals 3 damage to any target.
 *
 * The target is chosen (CR 601.2c) before the card is discarded (CR 601.2h).
 */
val SonicSeizure = card("Sonic Seizure") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "As an additional cost to cast this spell, discard a card at random.\n" +
        "Sonic Seizure deals 3 damage to any target."

    additionalCost(Costs.additional.DiscardCards(random = true))

    spell {
        val t = target(Targets.Any)
        effect = Effects.DealDamage(3, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "115"
        artist = "Terese Nielsen"
        imageUri = "https://cards.scryfall.io/normal/front/9/8/98eb9371-aa20-4790-baf8-a1ad95de39de.jpg?1783945145"
    }
}
