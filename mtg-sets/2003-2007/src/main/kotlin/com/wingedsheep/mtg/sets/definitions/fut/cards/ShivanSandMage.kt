package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Shivan Sand-Mage — Future Sight #108 (canonical printing)
 * {2}{R}{R} · Creature — Lizard Shaman · 3/2
 *
 * When this creature enters, choose one —
 * • Remove two time counters from target permanent or suspended card.
 * • Put two time counters on target permanent with a time counter on it or suspended card.
 * Suspend 4—{R}
 *
 * Timebender's modal trigger on an enters trigger: mode and target are chosen as it goes on the
 * stack, each mode carrying its own cross-zone target (any permanent, or one with a time counter,
 * unioned with a suspended card in exile per CR 702.62b's `suspended()`). Removal takes off as many
 * as are there, and emptying a suspended card's pile fires suspend's cast trigger on the spot.
 */
val ShivanSandMage = card("Shivan Sand-Mage") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Lizard Shaman"
    power = 3
    toughness = 2
    oracleText = "When this creature enters, choose one —\n" +
        "• Remove two time counters from target permanent or suspended card.\n" +
        "• Put two time counters on target permanent with a time counter on it or suspended card.\n" +
        "Suspend 4—{R} (Rather than cast this card from your hand, you may pay {R} and exile it with four " +
        "time counters on it. At the beginning of your upkeep, remove a time counter. When the last is " +
        "removed, you may cast it without paying its mana cost. It has haste.)"

    val suspendedCard = TargetFilter(GameObjectFilter.Any.suspended()).inZone(Zone.EXILE)

    triggeredAbility {
        trigger = Triggers.self.enters()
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
        description = "When this creature enters, choose one — Remove two time counters from target " +
            "permanent or suspended card; or put two time counters on target permanent with a time " +
            "counter on it or suspended card."
    }

    keywordAbility(KeywordAbility.suspend("{R}", 4))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "108"
        artist = "Dave Kendall"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/75d3e0ff-7738-4f5e-b35a-b9494095ab9f.jpg?1783943104"
        ruling("2007-05-01", "When Shivan Sand-Mage enters, if there are no suspended cards and no permanents with time counters on them, you can't choose the second mode. You'll have to choose the first mode, and will have to choose a permanent as a target (though, in this case, the ability won't do anything when it resolves).")
        ruling("2024-02-02", "If an effect refers to a \"suspended card,\" that means a card that (1) has suspend, (2) is in exile, and (3) has one or more time counters on it.")
        ruling("2024-02-02", "When the last time counter is removed, the second triggered ability of suspend (the one that lets you cast the card) triggers. It doesn't matter why the last time counter was removed or what effect removed it.")
    }
}
