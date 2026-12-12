package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unaryMinus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Death's Shadow
 * {B}
 * Creature — Avatar
 * 13/13
 *
 * This creature gets -X/-X, where X is your life total.
 *
 * A battlefield-only static on its own body (13/13 in every other zone, per the ruling). X is read
 * live, and a negative life total counts as 0 (2020-08-07 ruling), hence the `max(0, life)` floor.
 */
val DeathsShadow = card("Death's Shadow") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Avatar"
    power = 13
    toughness = 13
    oracleText = "This creature gets -X/-X, where X is your life total."

    staticAbility {
        val x = DynamicAmounts.nonNegative(DynamicAmounts.lifeTotal(Player.You))
        ability = GrantDynamicStats(filter = GroupFilter.source(), powerBonus = -x, toughnessBonus = -x)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "57"
        artist = "Howard Lyon"
        flavorText = "The shadow of the candle looms tall even as its light grows dim."
        imageUri = "https://cards.scryfall.io/normal/front/1/6/16e040c3-bf42-4a5b-aeb3-5dc9921151e5.jpg?1783942056"
        ruling(
            "2020-08-07",
            "Death's Shadow's ability applies only while Death's Shadow is on the battlefield. In all other zones, its power and toughness are 13."
        )
        ruling(
            "2020-08-07",
            "The value of X changes as you gain and lose life. It's not locked in as Death's Shadow enters the battlefield."
        )
        ruling("2020-08-07", "If your life total is negative, X is considered to be 0.")
        ruling("2020-08-07", "In a Two-Headed Giant game, your life total is your team's life total.")
    }
}
