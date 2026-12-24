package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Thelon of Havenwood
 * {G}{G}
 * Legendary Creature — Elf Druid
 * 2/2
 * Each Fungus creature gets +1/+1 for each spore counter on it.
 * {B}{G}, Exile a Fungus card from a graveyard: Put a spore counter on each Fungus on the battlefield.
 *
 * With one card to exile, "a single graveyard" and "a graveyard" are the same cost: any player's.
 */
val ThelonOfHavenwood = card("Thelon of Havenwood") {
    manaCost = "{G}{G}"
    colorIdentity = "BG"
    typeLine = "Legendary Creature — Elf Druid"
    power = 2
    toughness = 2
    oracleText = "Each Fungus creature gets +1/+1 for each spore counter on it.\n" +
        "{B}{G}, Exile a Fungus card from a graveyard: Put a spore counter on each Fungus on the battlefield."

    staticAbility {
        val sporesOnIt = DynamicAmounts.countersOn(EffectTarget.AffectedEntity, CounterType.SPORE)
        ability = GrantDynamicStats(
            filter = GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.FUNGUS)),
            powerBonus = sporesOnIt,
            toughnessBonus = sporesOnIt
        )
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{B}{G}"),
            Costs.ExileFromSingleGraveyard(count = 1, filter = GameObjectFilter.Any.withSubtype(Subtype.FUNGUS))
        )
        effect = Effects.ForEachInGroup(
            filter = GroupFilter(GameObjectFilter.Permanent.withSubtype(Subtype.FUNGUS)),
            effect = Effects.AddCounters(CounterType.SPORE, 1, EffectTarget.IterationEntity)
        )
        description = "{B}{G}, Exile a Fungus card from a graveyard: Put a spore counter on each Fungus on the battlefield."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "227"
        artist = "Kev Walker"
        flavorText = "\"The sight of my thallids still thriving is a bittersweet welcome to this cold waste.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/2/92b0be6d-9183-4938-b7a1-ae7f04ba78a0.jpg?1783943205"
        ruling(
            "2021-03-19",
            "Because damage remains marked on a creature until the damage is removed as the turn ends, nonlethal " +
                "damage dealt to a Fungus creature may become lethal if Thelon leaves the battlefield during that " +
                "turn or if spore counters are removed from the Fungus during that turn."
        )
    }
}
