package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Timebender
 * {U}
 * Creature — Human Wizard
 * 1/1
 * Morph {U}
 * When this creature is turned face up, choose one —
 * • Remove two time counters from target permanent or suspended card.
 * • Put two time counters on target permanent with a time counter on it or suspended card.
 *
 * A modal trigger ([ModalEffect.chooseOne]) whose mode and target are chosen as it goes on the
 * stack (the ruling), each mode carrying its own cross-zone target: any permanent, or one with a
 * time counter, unioned with a suspended card in exile (CR 702.62b, `suspended()`) — Clockspinning's
 * shape. Removal takes off as many as are there, and emptying a suspended card's pile fires
 * suspend's cast trigger on the spot.
 */
val Timebender = card("Timebender") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 1
    oracleText = "Morph {U} (You may cast this card face down as a 2/2 creature for {3}. Turn it face up any time for its morph cost.)\n" +
        "When this creature is turned face up, choose one —\n" +
        "• Remove two time counters from target permanent or suspended card.\n" +
        "• Put two time counters on target permanent with a time counter on it or suspended card."

    val suspendedCard = TargetFilter(GameObjectFilter.Any.suspended()).inZone(Zone.EXILE)

    triggeredAbility {
        trigger = Triggers.self.turnedFaceUp()
        effect = ModalEffect.chooseOne(
            mode("Remove two time counters from target permanent or suspended card.") {
                val t = target(TargetFilter.Permanent.or(suspendedCard))
                effect = Effects.RemoveCounters(CounterType.TIME, 2, t)
            },
            mode("Put two time counters on target permanent with a time counter on it or suspended card.") {
                val t = target(
                    TargetFilter(GameObjectFilter.Permanent.withCounter(CounterType.TIME)).or(suspendedCard)
                )
                effect = Effects.AddCounters(CounterType.TIME, 2, t)
            }
        )
        description = "When this creature is turned face up, choose one — Remove two time counters from " +
            "target permanent or suspended card; or put two time counters on target permanent with a " +
            "time counter on it or suspended card."
    }

    morph = "{U}"

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "50"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/6/2/62fdf8bd-a069-41ca-9cbb-deb7f53cbcbe.jpg?1783943159"
        ruling("2007-02-01", "The mode and target of the triggered ability are chosen when it's put on the stack.")
    }
}
