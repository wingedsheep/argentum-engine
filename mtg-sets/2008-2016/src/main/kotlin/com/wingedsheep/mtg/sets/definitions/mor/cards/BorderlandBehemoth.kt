package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Borderland Behemoth — MOR #87
 * {5}{R}{R} · Creature — Giant Warrior 4/4
 *
 * Trample
 * This creature gets +4/+4 for each other Giant you control.
 *
 * A self-only dynamic buff (Timberpack Wolf's shape) scaled by four: every *other* permanent you
 * control with the Giant subtype — changelings included, since the count reads projected types.
 */
val BorderlandBehemoth = card("Borderland Behemoth") {
    manaCost = "{5}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Giant Warrior"
    power = 4
    toughness = 4
    oracleText = "Trample\nThis creature gets +4/+4 for each other Giant you control."

    keywords(Keyword.TRAMPLE)

    staticAbility {
        val bonus = DynamicAmounts.battlefield(
            Player.You,
            GameObjectFilter.Permanent.withSubtype("Giant"),
            excludeSelf = true
        ).count() * 4
        ability = GrantDynamicStats(
            filter = GroupFilter.source(),
            powerBonus = bonus,
            toughnessBonus = bonus
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "87"
        artist = "Jesper Ejsing"
        flavorText = "Giants share nothing but their fury."
        imageUri = "https://cards.scryfall.io/normal/front/2/8/28ccfc78-b2d6-4eb7-b8bf-ba8bd876d2b8.jpg?1783942787"
    }
}
