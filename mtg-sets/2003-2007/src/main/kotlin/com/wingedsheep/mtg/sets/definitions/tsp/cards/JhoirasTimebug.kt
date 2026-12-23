package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Jhoira's Timebug — Time Spiral #257 (canonical printing)
 * {2} · Artifact Creature — Insect · 1/2
 *
 * The target needs no time counter; the counter is only checked on resolution. The "may" and the
 * remove-or-put choice are one three-way question, asked as the ability resolves.
 */
val JhoirasTimebug = card("Jhoira's Timebug") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Insect"
    power = 1
    toughness = 2
    oracleText = "{T}: Choose target permanent you control or suspended card you own. If that permanent or card " +
        "has a time counter on it, you may remove a time counter from it or put another time counter on it."

    activatedAbility {
        cost = Costs.Tap
        val t = target(
            TargetFilter.PermanentYouControl.or(
                TargetFilter(GameObjectFilter.Any.suspended().ownedByYou()).inZone(Zone.EXILE)
            )
        )
        effect = Effects.If(
            condition = Conditions.TargetHasCounter(CounterType.TIME, t),
            then = Effects.ChooseAction(
                listOf(
                    EffectChoice(
                        label = "Remove a time counter from it",
                        effect = Effects.RemoveCounters(CounterType.TIME, 1, t),
                    ),
                    EffectChoice(
                        label = "Put another time counter on it",
                        effect = Effects.AddCounters(CounterType.TIME, 1, t),
                    ),
                    EffectChoice(label = "Leave its time counters as they are", effect = Effects.Nothing),
                )
            ),
        )
        description = "{T}: Choose target permanent you control or suspended card you own. If that permanent " +
            "or card has a time counter on it, you may remove a time counter from it or put another time " +
            "counter on it."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "257"
        artist = "Dan Frazier"
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9ce2c6d7-505b-490b-9c6f-b5166c9ff71d.jpg?1783943198"
    }
}
