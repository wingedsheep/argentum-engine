package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient

/**
 * Plated Pegasus (Time Spiral #34)
 * {2}{W} · Creature — Pegasus 1/2
 *
 * The prevention is a continuous [PreventDamage] replacement capped at 1 (Sphere of Purity's
 * shape), scoped to *a spell* — any spell, whoever controls it — read as a damage source currently
 * on the stack (Hostility / Rem Karolus). [Recipient.Any] covers every permanent and every player,
 * the Pegasus included. Each damage event is matched per recipient, so a spell dealing damage to
 * several creatures and/or players has 1 prevented for each of them (ruling). Damage from
 * abilities, or from a permanent a spell became, is not a spell dealing damage and is untouched.
 */
val PlatedPegasus = card("Plated Pegasus") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Pegasus"
    power = 1
    toughness = 2
    oracleText = "Flash (You may cast this spell any time you could cast an instant.)\n" +
        "Flying\n" +
        "If a spell would deal damage to a permanent or player, prevent 1 damage that spell would " +
        "deal to that permanent or player."

    keywords(Keyword.FLASH, Keyword.FLYING)

    replacementEffect(
        PreventDamage(
            amount = DynamicAmounts.fixed(1),
            appliesTo = EventPattern.DamageEvent(
                recipient = Recipient.Any,
                source = GameObjectFilter.Any.currentlyIn(Zone.STACK),
            ),
        )
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "34"
        artist = "Greg Hildebrandt"
        imageUri = "https://cards.scryfall.io/normal/front/8/7/873fddf3-40e7-41ee-9519-98d0a5268fd1.jpg?1783943251"
        ruling("2006-09-25", "If a spell would deal damage to multiple creatures and/or players, Plated Pegasus will prevent 1 damage that the spell would deal to each of them.")
    }
}
