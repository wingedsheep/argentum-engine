package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.SearchDestination

/**
 * Lost Auramancers
 * {2}{W}{W}
 * Creature — Human Wizard
 * 3/3
 * Vanishing 3
 * When this creature dies, if it had no time counters on it, you may search your library for an
 * enchantment card, put it onto the battlefield, then shuffle.
 *
 * The time counters are the ones it had as it died, whatever killed it — the same last-known
 * reading as Chronozoa.
 */
val LostAuramancers = card("Lost Auramancers") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Wizard"
    power = 3
    toughness = 3
    oracleText = "Vanishing 3 (This creature enters with three time counters on it. At the beginning of your upkeep, remove a time counter from it. When the last is removed, sacrifice it.)\n" +
        "When this creature dies, if it had no time counters on it, you may search your library for an enchantment card, put it onto the battlefield, then shuffle."

    keywordAbility(KeywordAbility.vanishing(3))

    triggeredAbility {
        trigger = Triggers.self.dies()
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.lastKnownSourceCounters(CounterType.TIME), ComparisonOperator.EQ, 0
        )
        optional = true
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Enchantment,
            destination = SearchDestination.BATTLEFIELD
        )
        description = "When this creature dies, if it had no time counters on it, you may search your library for an enchantment card, put it onto the battlefield, then shuffle."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "11"
        artist = "Brandon Kitkouski"
        imageUri = "https://cards.scryfall.io/normal/front/8/3/834bfc49-9411-4a0f-b79b-d0d35f898952.jpg?1783943127"
        ruling("2021-03-19", "If an Aura is put onto the battlefield without being cast, the Aura's controller-to-be chooses what it will enchant as it enters the battlefield. An Aura put onto the battlefield this way doesn't target anything (so it could be attached to a permanent with shroud, for example), but the Aura's enchant ability restricts what it can be attached to. If the Aura can't legally be attached to anything, it remains in its current zone.")
    }
}
