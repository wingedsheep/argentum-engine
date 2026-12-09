package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantKeyword

/**
 * Thunderblust
 * {2}{R}{R}{R}
 * Creature — Elemental
 * 7/2
 * Haste
 * This creature has trample as long as it has a -1/-1 counter on it.
 * Persist
 */
val Thunderblust = card("Thunderblust") {
    manaCost = "{2}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    power = 7
    toughness = 2
    oracleText = "Haste\n" +
        "This creature has trample as long as it has a -1/-1 counter on it.\n" +
        "Persist (When this creature dies, if it had no -1/-1 counters on it, return it to the " +
        "battlefield under its owner's control with a -1/-1 counter on it.)"

    keywords(Keyword.HASTE, Keyword.PERSIST)

    // Filters.Self: GrantKeyword's default filter is attached-scope (Aura/Equipment shape).
    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantKeyword(Keyword.TRAMPLE, Filters.Self),
            condition = Conditions.SourceHasCounter(CounterType.MINUS_ONE_MINUS_ONE),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "63"
        artist = "Dan Murayama Scott"
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d5872624-7994-468c-9e16-4a771a0dbcfa.jpg?1783942681"
    }
}
