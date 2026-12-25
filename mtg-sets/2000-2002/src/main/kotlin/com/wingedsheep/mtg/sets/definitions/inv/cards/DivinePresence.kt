package com.wingedsheep.mtg.sets.definitions.inv.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.SetDamageAmount
import com.wingedsheep.sdk.scripting.events.AmountFilter
import com.wingedsheep.sdk.scripting.events.Recipient

/**
 * Divine Presence
 * {2}{W}
 * Enchantment
 * If a source would deal 4 or more damage to a permanent or player, that source deals 3
 * damage to that permanent or player instead.
 */
val DivinePresence = card("Divine Presence") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "If a source would deal 4 or more damage to a permanent or player, that source deals 3 damage to that permanent or player instead."

    replacementEffect(
        SetDamageAmount(
            amount = 3,
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.Any, amount = AmountFilter.AtLeast(4))
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Ron Spears"
        imageUri = "https://cards.scryfall.io/normal/front/2/8/28cb898d-d6ce-410a-83bf-37962cca2735.jpg?1562903314"
    }
}
