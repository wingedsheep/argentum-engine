package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Pendelhaven Elder
 * {1}{G}
 * Creature — Elf Shaman
 * 1/1
 * {T}: Each 1/1 creature you control gets +1/+2 until end of turn.
 */
val PendelhavenElder = card("Pendelhaven Elder") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Shaman"
    power = 1
    toughness = 1
    oracleText = "{T}: Each 1/1 creature you control gets +1/+2 until end of turn."

    activatedAbility {
        cost = Costs.Tap
        effect = Patterns.Group.modifyStatsForAll(
            power = 1,
            toughness = 2,
            filter = GroupFilter(
                GameObjectFilter.Creature.power(1).toughnessAtLeast(1).toughnessAtMost(1).youControl()
            ),
        )
        description = "{T}: Each 1/1 creature you control gets +1/+2 until end of turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "209"
        artist = "Pete Venters"
        flavorText = "The elder who carries the ancestral mantle of Jacques le Vert is tasked with his ancient " +
            "mission: to protect the creatures of Pendelhaven."
        imageUri = "https://cards.scryfall.io/normal/front/6/3/63d759b5-1739-414e-9616-723625883ebf.jpg?1783943209"
        ruling(
            "2021-03-19",
            "Pendelhaven Elder's ability affects only 1/1 creatures you control at the time it resolves. Creatures " +
                "you begin to control later in the turn or that become 1/1 later in the turn won't get +1/+2."
        )
        ruling(
            "2021-03-19",
            "Pendelhaven Elder's ability looks at each creature's actual power and toughness taking into account " +
                "counters and effects that raise or lower its power and/or toughness, not just its base power and " +
                "toughness."
        )
    }
}
