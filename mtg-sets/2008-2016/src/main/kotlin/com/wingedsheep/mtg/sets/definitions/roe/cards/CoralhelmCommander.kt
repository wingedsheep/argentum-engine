package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.levelStriation
import com.wingedsheep.sdk.dsl.levelUp
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Coralhelm Commander
 * {U}{U}
 * Creature — Merfolk Soldier
 * 2/2
 *
 * Level up {1} ({1}: Put a level counter on this. Level up only as a sorcery.)
 * LEVEL 2-3 — 3/3, Flying
 * LEVEL 4+ — 4/4, Flying, Other Merfolk creatures you control get +1/+1.
 */
val CoralhelmCommander = card("Coralhelm Commander") {
    manaCost = "{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Soldier"
    oracleText = "Level up {1} ({1}: Put a level counter on this. Level up only as a sorcery.)\n" +
        "LEVEL 2-3\n3/3\nFlying\n" +
        "LEVEL 4+\n4/4\nFlying\nOther Merfolk creatures you control get +1/+1."
    power = 2
    toughness = 2

    levelUp("{1}")
    levelStriation(2, 3, power = 3, toughness = 3) { keywords(Keyword.FLYING) }
    levelStriation(4, power = 4, toughness = 4) {
        keywords(Keyword.FLYING)
        staticAbility(
            ModifyStats(
                1, 1,
                GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.MERFOLK).youControl(), excludeSelf = true),
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "57"
        artist = "Jaime Jones"
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4f8d1bea-58cd-4483-a70a-0330ad5ab4a1.jpg?1783941999"
    }
}
