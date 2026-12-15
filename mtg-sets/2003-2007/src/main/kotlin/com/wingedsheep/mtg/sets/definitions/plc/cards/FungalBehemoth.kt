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
 * Fungal Behemoth
 * {3}{G}
 * Creature — Fungus
 * * / *
 * Fungal Behemoth's power and toughness are each equal to the number of +1/+1 counters on
 * creatures you control.
 * Suspend X—{X}{G}{G}. X can't be 0.
 * Whenever a time counter is removed from this card while it's exiled, you may put a +1/+1
 * counter on target creature.
 *
 * The P/T is a characteristic-defining ability summing +1/+1 counters over every creature you
 * control, the Behemoth included — its own counters then also pump it on top of that base
 * (ruling 2007-02-01: two on itself and three elsewhere make a 7/7). The suspend half is the
 * Detritivore / Roiling Horror shape: `suspendX` plus a per-counter `losesCounters(TIME)` trigger
 * that functions from exile.
 */
val FungalBehemoth = card("Fungal Behemoth") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Fungus"
    oracleText = "Fungal Behemoth's power and toughness are each equal to the number of +1/+1 counters on creatures you control.\n" +
        "Suspend X—{X}{G}{G}. X can't be 0. (Rather than cast this card from your hand, you may pay {X}{G}{G} and exile it with X time counters on it. At the beginning of your upkeep, remove a time counter. When the last is removed, you may cast it without paying its mana cost. It has haste.)\n" +
        "Whenever a time counter is removed from this card while it's exiled, you may put a +1/+1 counter on target creature."

    dynamicStats(
        DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature)
            .totalCounters(CounterType.PLUS_ONE_PLUS_ONE)
    )
    keywordAbility(KeywordAbility.suspendX("{X}{G}{G}"))

    triggeredAbility {
        trigger = Triggers.self.losesCounters(CounterType.TIME, perCounter = true)
        triggerZone = Zone.EXILE
        val creature = target(TargetFilter.Creature)
        optional = true
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, creature)
        description = "Whenever a time counter is removed from this card while it's exiled, you may put a +1/+1 counter on target creature."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "128"
        artist = "Mark Tedin"
        imageUri = "https://cards.scryfall.io/normal/front/5/3/53c1910b-9475-4551-b9a0-4b24511a6f98.jpg?1783943141"
        ruling("2007-02-01", "Any +1/+1 counters on Fungal Behemoth itself count toward its base power and toughness, then give it a power and toughness bonus. For example, if there are two +1/+1 counters on Fungal Behemoth and three on other creatures you control, Fungal Behemoth is a 7/7 creature.")
        ruling("2024-02-02", "If this is suspended, then when the last time counter is removed from it, both its triggered ability and the \"you may cast this spell\" part of the suspend ability will trigger. They can be put on the stack in either order.")
    }
}
