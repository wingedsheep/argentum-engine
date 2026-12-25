package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.events.Recipient

val StickFearlessMentor = card("Stick, Fearless Mentor") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Monk Hero"
    power = 2
    toughness = 1
    oracleText = "First strike\n" +
        "Whenever a source you control deals damage to you, exile the top card of your library. You may " +
        "play it until the end of your next turn. This ability triggers only once each turn."

    keywords(Keyword.FIRST_STRIKE)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Any.youControl()).dealsDamage(Recipient.You)
        oncePerTurn = true
        effect = Patterns.Exile.impulse(1, MayPlayExpiry.UntilEndOfNextTurn)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "706"
        artist = "Wayne Wu"
        flavorText = "\"Every strength was a weakness once. Don't you ever forget it.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/5/75147899-6eda-41dd-acec-cfe09dc38ba2.jpg?1783903045"
    }
}
