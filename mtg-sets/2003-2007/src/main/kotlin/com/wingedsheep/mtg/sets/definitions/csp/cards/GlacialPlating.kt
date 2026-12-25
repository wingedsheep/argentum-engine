package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val GlacialPlating = card("Glacial Plating") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Snow Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Cumulative upkeep {S} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it. {S} can be paid with " +
        "one mana from a snow source.)\n" +
        "Enchanted creature gets +3/+3 for each age counter on this Aura."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    cumulativeUpkeep(ManaCost.parse("{S}"))

    val bonus = DynamicAmounts.countersOnSelf(CounterType.AGE) * 3
    staticAbility {
        ability = GrantDynamicStats(
            filter = Filters.EnchantedCreature,
            powerBonus = bonus,
            toughnessBonus = bonus
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "7"
        artist = "Brian Despain"
        imageUri = "https://cards.scryfall.io/normal/front/5/5/55742f0f-a894-48c3-82b1-dfc3d8390dc3.jpg?1783943371"
    }
}
