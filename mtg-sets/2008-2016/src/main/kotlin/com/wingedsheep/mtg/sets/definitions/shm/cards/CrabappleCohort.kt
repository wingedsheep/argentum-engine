package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats

/**
 * Crabapple Cohort
 * {4}{G}
 * Creature — Treefolk Warrior
 * 4/4
 * This creature gets +1/+1 as long as you control another green creature.
 */
val CrabappleCohort = card("Crabapple Cohort") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Treefolk Warrior"
    power = 4
    toughness = 4
    oracleText = "This creature gets +1/+1 as long as you control another green creature."

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(1, 1, Filters.Self),
            condition = Conditions.YouControl(
                GameObjectFilter.Creature.withColor(Color.GREEN),
                excludeSelf = true
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "109"
        artist = "Richard Whitters"
        flavorText = "Seven wives made seven pies from seven apples, each plucked from its branches. Now bare and bitter, it comes to exact its price: one apple, one bone."
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8c17b102-a25d-4fff-8718-3bdd53092552.jpg?1783942745"
    }
}
