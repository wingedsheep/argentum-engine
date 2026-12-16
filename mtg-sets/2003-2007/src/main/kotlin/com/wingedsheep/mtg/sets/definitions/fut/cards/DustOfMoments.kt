package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Dust of Moments
 * {2}{W}
 * Instant
 * Choose one —
 * • Remove two time counters from each permanent and each suspended card.
 * • Put two time counters on each permanent with a time counter on it and each suspended card.
 *
 * Timebender's two modes made global: each mode gathers the permanents (every one, or only those
 * with a time counter) and every player's suspended cards in exile (CR 702.62b, `suspended()`)
 * before any counter moves, then walks both collections. Removal takes off as many as are there,
 * and emptying a suspended card's pile fires suspend's cast trigger once the spell has resolved.
 */
val DustOfMoments = card("Dust of Moments") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Remove two time counters from each permanent and each suspended card.\n" +
        "• Put two time counters on each permanent with a time counter on it and each suspended card."

    spell {
        modal(chooseCount = 1) {
            mode("Remove two time counters from each permanent and each suspended card") {
                effect = Effects.Pipeline {
                    val permanents = gather(GameObjectFilter.Permanent)
                    val suspended = gather(Zone.EXILE, Player.Each, GameObjectFilter.Any.suspended())
                    run(
                        Effects.ForEachInCollection(
                            permanents,
                            Effects.RemoveCounters(CounterType.TIME, 2, EffectTarget.IterationEntity)
                        )
                    )
                    run(
                        Effects.ForEachInCollection(
                            suspended,
                            Effects.RemoveCounters(CounterType.TIME, 2, EffectTarget.IterationEntity)
                        )
                    )
                }
            }
            mode("Put two time counters on each permanent with a time counter on it and each suspended card") {
                effect = Effects.Pipeline {
                    val permanents = gather(GameObjectFilter.Permanent.withCounter(CounterType.TIME))
                    val suspended = gather(Zone.EXILE, Player.Each, GameObjectFilter.Any.suspended())
                    run(
                        Effects.ForEachInCollection(
                            permanents,
                            Effects.AddCounters(CounterType.TIME, 2, EffectTarget.IterationEntity)
                        )
                    )
                    run(
                        Effects.ForEachInCollection(
                            suspended,
                            Effects.AddCounters(CounterType.TIME, 2, EffectTarget.IterationEntity)
                        )
                    )
                }
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "5"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1d2c8f6f-8dcd-4b47-bc79-9657824cf1b7.jpg?1783943130"
    }
}
