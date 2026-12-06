package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Ruthless Cullblade
 * {1}{B}
 * Creature — Vampire Warrior
 * 2/1
 * This creature gets +2/+1 as long as an opponent has 10 or less life.
 */
val RuthlessCullblade = card("Ruthless Cullblade") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire Warrior"
    power = 2
    toughness = 1
    oracleText = "This creature gets +2/+1 as long as an opponent has 10 or less life."

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(2, 1, GroupFilter.source()),
            condition = Conditions.AnOpponentLifeAtMost(10),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "65"
        artist = "rk post"
        flavorText = "She wields a blade as bloodthirsty and elegant as herself."
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1da2dc92-0352-4757-8249-67f08a2464d1.jpg?1783942054"
    }
}
