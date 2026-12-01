package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Grim Affliction
 * {2}{B}
 * Instant
 * Put a -1/-1 counter on target creature, then proliferate. (Choose any number of permanents
 * and/or players, then give each another counter of each kind already there.)
 */
val GrimAffliction = card("Grim Affliction") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Put a -1/-1 counter on target creature, then proliferate. (Choose any number of permanents and/or players, then give each another counter of each kind already there.)"

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, t) then Effects.Proliferate()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "63"
        artist = "Erica Yang"
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9d5c8ba8-d9f4-440c-8e0b-93699df6343e.jpg?1783941313"
    }
}
