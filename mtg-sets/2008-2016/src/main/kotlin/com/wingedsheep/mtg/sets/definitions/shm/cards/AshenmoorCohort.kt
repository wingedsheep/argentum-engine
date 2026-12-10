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
 * Ashenmoor Cohort
 * {5}{B}
 * Creature — Elemental Warrior
 * 4/3
 * This creature gets +1/+1 as long as you control another black creature.
 */
val AshenmoorCohort = card("Ashenmoor Cohort") {
    manaCost = "{5}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Elemental Warrior"
    power = 4
    toughness = 3
    oracleText = "This creature gets +1/+1 as long as you control another black creature."

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(1, 1, Filters.Self),
            condition = Conditions.YouControl(
                GameObjectFilter.Creature.withColor(Color.BLACK),
                excludeSelf = true
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "56"
        artist = "Lucio Parrillo"
        flavorText = "\"None will concede a place for us in this world. If it is not for us, neither shall it be for them. We rest not until they choke in its cold ashes.\"\n—Illulia of Nighthearth"
        imageUri = "https://cards.scryfall.io/normal/front/e/b/ebdef552-17d0-4b48-868e-058af02101be.jpg?1783942757"
    }
}
