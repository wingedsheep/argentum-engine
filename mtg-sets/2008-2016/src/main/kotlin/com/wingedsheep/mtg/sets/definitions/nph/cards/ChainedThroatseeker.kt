package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Chained Throatseeker
 * {5}{U}
 * Creature — Phyrexian Horror
 * 5/5
 *
 * Infect
 * This creature can't attack unless defending player is poisoned.
 *
 * "Poisoned" means having one or more poison counters. `CantAttackUnless` evaluates its condition
 * per declared defender, binding `Player.DefendingPlayer` to the player being attacked (or the
 * controller of the attacked planeswalker/battle), so in multiplayer it may attack a poisoned
 * opponent but not an unpoisoned one.
 */
val ChainedThroatseeker = card("Chained Throatseeker") {
    manaCost = "{5}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Phyrexian Horror"
    power = 5
    toughness = 5
    oracleText = "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)\n" +
        "This creature can't attack unless defending player is poisoned."

    keywords(Keyword.INFECT)

    staticAbility {
        ability = CantAttackUnless(Conditions.PoisonCountersAtLeast(1, Player.DefendingPlayer))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "30"
        artist = "Stephan Martiniere"
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3a7bb447-c2b0-429e-bf82-02d6a966fe73.jpg?1783941321"
    }
}
