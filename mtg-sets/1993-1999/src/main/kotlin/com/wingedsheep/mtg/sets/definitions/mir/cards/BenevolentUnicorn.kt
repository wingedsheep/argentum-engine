package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyDamageAmount
import com.wingedsheep.sdk.scripting.events.Recipient

val BenevolentUnicorn = card("Benevolent Unicorn") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Unicorn"
    power = 1
    toughness = 2
    oracleText = "If a spell would deal damage to a permanent or player, it deals that much damage minus 1 to that " +
        "permanent or player instead."

    replacementEffect(
        ModifyDamageAmount(
            modifier = -1,
            appliesTo = EventPattern.DamageEvent(
                recipient = Recipient.Any,
                source = GameObjectFilter.Any.currentlyIn(Zone.STACK)
            )
        )
    )

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "4"
        artist = "David A. Cherry"
        flavorText = "The best use for a unicorn's horn is to adorn a unicorn.\n—Femeref adage"
        imageUri = "https://cards.scryfall.io/normal/front/2/a/2a243bd7-af98-4e44-af6e-3b0b71d4837b.jpg?1783947125"
    }
}
