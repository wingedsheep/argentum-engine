package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Detritivore
 * {2}{R}{R}
 * Creature — Lhurgoyf
 * * / *
 * Detritivore's power and toughness are each equal to the number of nonbasic land cards in your
 * opponents' graveyards.
 * Suspend X—{X}{3}{R}. X can't be 0.
 * Whenever a time counter is removed from this card while it's exiled, destroy target nonbasic land.
 *
 * The P/T is a characteristic-defining ability counted over every opponent's graveyard
 * (Wight of Precinct Six pattern). The suspend half is Roiling Horror's shape: `suspendX` plus a
 * per-counter `losesCounters(TIME)` trigger that functions from exile. The destroy is mandatory —
 * with no opposing nonbasic land you must target your own (ruling 2007-02-01).
 */
val Detritivore = card("Detritivore") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Lhurgoyf"
    oracleText = "Detritivore's power and toughness are each equal to the number of nonbasic land cards in your opponents' graveyards.\n" +
        "Suspend X—{X}{3}{R}. X can't be 0. (Rather than cast this card from your hand, you may pay {X}{3}{R} and exile it with X time counters on it. At the beginning of your upkeep, remove a time counter. When the last is removed, you may cast it without paying its mana cost. It has haste.)\n" +
        "Whenever a time counter is removed from this card while it's exiled, destroy target nonbasic land."

    dynamicStats(
        DynamicAmounts.count(Player.EachOpponent, Zone.GRAVEYARD, GameObjectFilter.NonbasicLand)
    )
    keywordAbility(KeywordAbility.suspendX("{X}{3}{R}"))

    triggeredAbility {
        trigger = Triggers.self.losesCounters(CounterType.TIME, perCounter = true)
        triggerZone = Zone.EXILE
        val land = target(TargetFilter.NonbasicLand)
        effect = Effects.Destroy(land)
        description = "Whenever a time counter is removed from this card while it's exiled, destroy target nonbasic land."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "96"
        artist = "Paolo Parente"
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2ec01f4b-b3df-4e2b-ae93-2f2d0cc279bd.jpg?1783943150"
        ruling("2007-02-01", "The triggered ability is mandatory. If no other player has any nonbasic lands on the battlefield, you must target one of your own.")
        ruling("2024-02-02", "If this is suspended, then when the last time counter is removed from it, both its triggered ability and the \"you may cast this spell\" part of the suspend ability will trigger. They can be put on the stack in either order.")
    }
}
