package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Timecrafting
 * {X}{R}
 * Instant
 * Choose one —
 * • Remove X time counters from target permanent or suspended card.
 * • Put X time counters on target permanent with a time counter on it or suspended card.
 *
 * Timebender's two modes with X in place of two: each mode carries its own cross-zone target —
 * any permanent, or one with a time counter, unioned with a suspended card in exile
 * (CR 702.62b, `suspended()`). Removal takes off as many as are there, and emptying a suspended
 * card's pile fires suspend's cast trigger on the spot.
 */
val Timecrafting = card("Timecrafting") {
    manaCost = "{X}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Remove X time counters from target permanent or suspended card.\n" +
        "• Put X time counters on target permanent with a time counter on it or suspended card."

    val suspendedCard = TargetFilter(GameObjectFilter.Any.suspended()).inZone(Zone.EXILE)

    spell {
        modal(chooseCount = 1) {
            mode("Remove X time counters from target permanent or suspended card") {
                val t = target(TargetFilter.Permanent.or(suspendedCard))
                effect = Effects.RemoveCounters(CounterType.TIME, DynamicAmounts.xValue(), t)
            }
            mode("Put X time counters on target permanent with a time counter on it or suspended card") {
                val t = target(
                    TargetFilter(GameObjectFilter.Permanent.withCounter(CounterType.TIME)).or(suspendedCard)
                )
                effect = Effects.AddDynamicCounters(CounterType.TIME, DynamicAmounts.xValue(), t)
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "109"
        artist = "Volkan Baǵa"
        flavorText = "Oddly, an unstable time stream makes wizards want to tinker with it even more."
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fd6da5ef-7e5b-4536-ad28-6fe66f3e0438.jpg?1783943146"
    }
}
