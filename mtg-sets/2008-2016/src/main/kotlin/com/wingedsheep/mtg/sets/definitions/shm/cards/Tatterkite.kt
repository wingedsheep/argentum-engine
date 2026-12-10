package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantReceiveCounters
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Tatterkite
 * {3}
 * Artifact Creature — Scarecrow
 * 2/1
 *
 * Flying
 * This creature can't have counters put on it.
 *
 * Every kind of counter is barred ([CantReceiveCounters] over the source, as Melira's Keepers),
 * so wither damage does nothing to it and persist returns it without a -1/-1 counter.
 */
val Tatterkite = card("Tatterkite") {
    manaCost = "{3}"
    typeLine = "Artifact Creature — Scarecrow"
    power = 2
    toughness = 1
    oracleText = "Flying\nThis creature can't have counters put on it."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = CantReceiveCounters(GroupFilter.source())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "264"
        artist = "Ron Brown"
        flavorText = "\"I rigged it together from wicker and scrap, yet somehow I find it unalterably perfect.\"\n—Braenna, cobblesmith"
        imageUri = "https://cards.scryfall.io/normal/front/d/f/dfaf852c-b8a9-44d4-b2cd-3f1e071a8be9.jpg?1783942708"
        ruling("2008-05-01", "Tatterkite's ability prevents any kind of counter from being placed on it, not just -1/-1 counters.")
        ruling("2008-05-01", "A spell or ability whose effect would put a counter on Tatterkite simply doesn't affect it. The spell or ability isn't countered. If it would put counters on any other creatures, it continues to do so.")
        ruling("2008-05-01", "If Tatterkite is dealt damage by a creature with wither, that damage has no effect. It's not prevented; it just doesn't do anything. Abilities that trigger on damage being dealt will still trigger.")
        ruling("2008-05-01", "You can't pay a cost that includes putting a counter on Tatterkite. For example, if Tatterkite is the only creature you control, you can't cast Scarscale Ritual because you can't pay the additional cost.")
        ruling("2008-05-01", "If Tatterkite would enter with counters on it, it enters but doesn't have those counters. For example, if an effect grants it persist and then it's destroyed, it returns to the battlefield without a -1/-1 counter on it.")
    }
}
