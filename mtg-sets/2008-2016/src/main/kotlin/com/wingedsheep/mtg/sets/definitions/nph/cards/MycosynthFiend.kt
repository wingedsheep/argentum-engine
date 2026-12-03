package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Mycosynth Fiend — New Phyrexia #117 (earliest printing)
 * {2}{G} · Creature — Phyrexian Horror · 2/2
 *
 * This creature gets +1/+1 for each poison counter your opponents have.
 *
 * A self-targeted [GrantDynamicStats] whose bonus is the poison-counter total across every
 * opponent ([Player.EachOpponent] sums in multiplayer), recomputed continuously in layer 7c.
 */
val MycosynthFiend = card("Mycosynth Fiend") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Phyrexian Horror"
    power = 2
    toughness = 2
    oracleText = "This creature gets +1/+1 for each poison counter your opponents have."

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.source(),
            powerBonus = DynamicAmounts.playerCounterCount(CounterType.POISON, Player.EachOpponent),
            toughnessBonus = DynamicAmounts.playerCounterCount(CounterType.POISON, Player.EachOpponent)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "117"
        artist = "Kev Walker"
        flavorText = "\"I wish I could take credit for it, but nature progresses on its own, just the way it should.\"\n—Vorinclex, Voice of Hunger"
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bdcd1b8e-9f1f-48a3-b7a1-43a32cc03bb1.jpg?1783941301"
    }
}
