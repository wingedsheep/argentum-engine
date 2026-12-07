package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Uril, the Miststalker — Alara Reborn #124 (canonical printing)
 * {2}{R}{G}{W} · Legendary Creature — Beast · 5/5
 *
 * Hexproof
 * Uril gets +2/+2 for each Aura attached to it.
 *
 * Rabid Wombat's [DynamicAmounts.aurasAttachedToSelf] bonus on a hexproof body.
 */
val UrilTheMiststalker = card("Uril, the Miststalker") {
    manaCost = "{2}{R}{G}{W}"
    colorIdentity = "GRW"
    typeLine = "Legendary Creature — Beast"
    power = 5
    toughness = 5
    oracleText = "Hexproof (This creature can't be the target of spells or abilities your opponents control.)\n" +
        "Uril gets +2/+2 for each Aura attached to it."

    keywords(Keyword.HEXPROOF)

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.source(),
            powerBonus = DynamicAmounts.aurasAttachedToSelf() * 2,
            toughnessBonus = DynamicAmounts.aurasAttachedToSelf() * 2
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "124"
        artist = "Jaime Jones"
        flavorText = "It strides through the whitecover, mists in which even gargantuans can hide."
        imageUri = "https://cards.scryfall.io/normal/front/1/1/11e22185-47d0-465b-8181-afe194af5cac.jpg"
    }
}
