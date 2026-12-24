package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RedirectZoneChange
import com.wingedsheep.sdk.scripting.ZoneChangeCause

/**
 * Dodecapod — Apocalypse #134
 * {4} · Artifact Creature — Golem · 3/3
 *
 * If a spell or ability an opponent controls causes you to discard this card, put it onto the
 * battlefield with two +1/+1 counters on it instead of putting it into your graveyard.
 *
 * Loxodon Smiter's discard replacement, arriving with two +1/+1 counters.
 */
val Dodecapod = card("Dodecapod") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    power = 3
    toughness = 3
    oracleText = "If a spell or ability an opponent controls causes you to discard this card, put it onto the " +
        "battlefield with two +1/+1 counters on it instead of putting it into your graveyard."

    replacementEffect(
        RedirectZoneChange(
            newDestination = Zone.BATTLEFIELD,
            appliesTo = EventPattern.ZoneChangeEvent(
                filter = GameObjectFilter.Any,
                from = Zone.HAND,
                to = Zone.GRAVEYARD
            ),
            selfOnly = true,
            requiredCause = ZoneChangeCause.DiscardedByOpponentEffect,
            counters = mapOf(CounterType.PLUS_ONE_PLUS_ONE to 2)
        )
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "134"
        artist = "John Howe"
        imageUri = "https://cards.scryfall.io/normal/front/d/e/ded8b992-a1c2-4e43-ad0a-ea3995a3c8b8.jpg?1783945327"
        ruling(
            "2022-12-08",
            "If a spell or ability an opponent controls causes you to choose a card to discard and you " +
                "discard Dodecapod, you'll put it onto the battlefield."
        )
        ruling(
            "2022-12-08",
            "If you discard Dodecapod and put it onto the battlefield, you've still discarded it. Abilities " +
                "that trigger whenever you discard a card will trigger."
        )
        ruling(
            "2022-12-08",
            "If the spell or ability that caused you to discard Dodecapod refers to \"the discarded card\" or " +
                "similar, it refers to the Dodecapod on the battlefield."
        )
    }
}
