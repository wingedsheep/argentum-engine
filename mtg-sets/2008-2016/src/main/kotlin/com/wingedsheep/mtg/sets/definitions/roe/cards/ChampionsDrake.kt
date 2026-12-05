package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats

/**
 * Champion's Drake
 * {1}{U}
 * Creature — Drake
 * 1/1
 *
 * Flying
 * This creature gets +3/+3 as long as you control a creature with three or more level counters on it.
 *
 * The bonus is a [ConditionalStaticAbility] over [Filters.Self] gated by [Conditions.YouControl] on a
 * creature `withCounter(LEVEL, atLeast = 3)` — re-read continuously, so it comes and goes with the
 * leveler's counters. Any creature counts, not only levelers.
 */
val ChampionsDrake = card("Champion's Drake") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Drake"
    oracleText = "Flying\n" +
        "This creature gets +3/+3 as long as you control a creature with three or more level counters on it."
    power = 1
    toughness = 1

    keywords(Keyword.FLYING)

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(3, 3, Filters.Self),
            condition = Conditions.YouControl(GameObjectFilter.Creature.withCounter(CounterType.LEVEL, atLeast = 3)),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "56"
        artist = "Lars Grant-West"
        flavorText = "\"'Fraid of heights? Ride a horse. 'Fraid of missing out? Rein up a drake.\"\n—Trinda, Hada spy patrol"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/7585316f-ba3d-4472-9a7e-7db6f6dd9d15.jpg?1783942000"
    }
}
