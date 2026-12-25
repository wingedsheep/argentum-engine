package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.SetDamageAmount
import com.wingedsheep.sdk.scripting.events.Recipient

/**
 * Equal Treatment — Torment #4
 * {1}{W} · Instant
 *
 * If any source would deal 1 or more damage to a permanent or player this turn, it deals 2 damage
 * to that permanent or player instead.
 * Draw a card.
 *
 * "1 or more" needs no threshold: 0 damage isn't dealt at all (CR 120.8), so there is nothing to
 * replace.
 */
val EqualTreatment = card("Equal Treatment") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "If any source would deal 1 or more damage to a permanent or player this turn, it deals 2 damage " +
        "to that permanent or player instead.\n" +
        "Draw a card."

    spell {
        effect = Effects.GrantReplacementEffect(
            SetDamageAmount(amount = 2, appliesTo = EventPattern.DamageEvent(recipient = Recipient.Any)),
        ) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "4"
        artist = "Greg Hildebrandt & Tim Hildebrandt"
        imageUri = "https://cards.scryfall.io/normal/front/3/1/310cb525-9299-471e-b310-392353b25472.jpg?1783945170"
    }
}
