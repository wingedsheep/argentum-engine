package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanBlockAdditionalForCreatureGroup
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Cenn's Tactician
 * {W}
 * Creature — Kithkin Soldier
 * 1/1
 *
 * {W}, {T}: Put a +1/+1 counter on target Soldier creature.
 * Each creature you control with a +1/+1 counter on it can block an additional creature each combat.
 *
 * The block allowance is cumulative across multiple Tacticians (2008-04-01 ruling): each copy
 * contributes its own `CanBlockAdditional` modification, and the projection sums them.
 */
val CennsTactician = card("Cenn's Tactician") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kithkin Soldier"
    power = 1
    toughness = 1
    oracleText = "{W}, {T}: Put a +1/+1 counter on target Soldier creature.\n" +
        "Each creature you control with a +1/+1 counter on it can block an additional creature each combat."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap)
        val t = target(TargetFilter.Creature.withSubtype(Subtype.SOLDIER))
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
        description = "Put a +1/+1 counter on target Soldier creature."
    }

    staticAbility {
        ability = CanBlockAdditionalForCreatureGroup(
            count = 1,
            filter = GroupFilter(GameObjectFilter.Creature.youControl().withCounter(CounterType.PLUS_ONE_PLUS_ONE)),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "5"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "The choke point was the plan, but devoted camaraderie was always her strategy."
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d998c949-4791-477f-ab8d-e625199623ad.jpg?1783942807"
        ruling(
            "2008-04-01",
            "The second ability is cumulative. That is, each creature you control with any +1/+1 counters on it can block an additional creature for each Cenn's Tactician you control. Cenn's Tactician doesn't care whether the creature has any +1/+1 counters on it beyond the first."
        )
    }
}
