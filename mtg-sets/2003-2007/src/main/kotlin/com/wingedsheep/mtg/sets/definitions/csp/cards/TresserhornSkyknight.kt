package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient

/**
 * First strike and double strike are separate keywords (CR 702.4, 702.7), so a creature with only
 * double strike doesn't match the source filter and its damage is dealt as normal.
 */
val TresserhornSkyknight = card("Tresserhorn Skyknight") {
    manaCost = "{5}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Knight"
    power = 5
    toughness = 3
    oracleText = "Flying\n" +
        "Prevent all damage that would be dealt to this creature by creatures with first strike."

    keywords(Keyword.FLYING)

    replacementEffect(
        PreventDamage(
            appliesTo = EventPattern.DamageEvent(
                recipient = Recipient.Self,
                source = GameObjectFilter.Creature.withKeyword(Keyword.FIRST_STRIKE)
            )
        )
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "73"
        artist = "Dan Dos Santos"
        flavorText = "Kjeldorans who fled battle were exiled to the wastes. Those who strayed near Tresserhorn were pressed into service in Haakon's army."
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b852d9f9-069d-419a-b8d1-db30c72aaac6.jpg?1783943345"
        ruling(
            "2006-07-15",
            "Damage that would be dealt to Tresserhorn Skyknight by creatures with double strike is dealt " +
                "as normal."
        )
        ruling(
            "2006-07-15",
            "All damage (not just combat damage and not just first-strike combat damage) that would be " +
                "dealt to Tresserhorn Skyknight by creatures with first strike is prevented."
        )
    }
}
