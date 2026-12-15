package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Fury Charm
 * {1}{R}
 * Instant
 * Choose one —
 * • Destroy target artifact.
 * • Target creature gets +1/+1 and gains trample until end of turn.
 * • Remove two time counters from target permanent or suspended card.
 *
 * The last mode is Timebender's: any permanent unioned with a suspended card in exile
 * (CR 702.62b, `suspended()`) as one cross-zone target. Removal takes off as many as are there
 * (the ruling), and emptying a suspended card's pile fires suspend's cast trigger on the spot.
 */
val FuryCharm = card("Fury Charm") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Destroy target artifact.\n" +
        "• Target creature gets +1/+1 and gains trample until end of turn.\n" +
        "• Remove two time counters from target permanent or suspended card."

    spell {
        modal(chooseCount = 1) {
            mode("Destroy target artifact") {
                val t = target(TargetFilter.Artifact)
                effect = Effects.Destroy(t)
            }
            mode("Target creature gets +1/+1 and gains trample until end of turn") {
                val t = target(TargetFilter.Creature)
                effect = Effects.ModifyStats(1, 1, t) then Effects.GrantKeyword(Keyword.TRAMPLE, t)
            }
            mode("Remove two time counters from target permanent or suspended card") {
                val t = target(
                    TargetFilter.Permanent.or(TargetFilter(GameObjectFilter.Any.suspended()).inZone(Zone.EXILE))
                )
                effect = Effects.RemoveCounters(CounterType.TIME, 2, t)
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "100"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/25e891f1-79fa-43dc-817b-c7838cd03d5f.jpg?1783943147"
        ruling("2017-11-17", "If a permanent or suspended card has only one time counter on it, Fury Charm's last mode removes that one counter.")
    }
}
