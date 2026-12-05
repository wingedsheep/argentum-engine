package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.conditions.Exists
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Loam Lion
 * {W}
 * Creature — Cat
 * 1/1
 * This creature gets +1/+2 as long as you control a Forest.
 *
 * Same shape as Kird Ape: a [ConditionalStaticAbility] over a self [ModifyStats], gated on an
 * [Exists] Forest land you control.
 */
val LoamLion = card("Loam Lion") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Cat"
    power = 1
    toughness = 1
    oracleText = "This creature gets +1/+2 as long as you control a Forest."

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(1, 2, Filters.Self),
            condition = Exists(Player.You, Zone.BATTLEFIELD, GameObjectFilter.Land.withSubtype("Forest")),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "13"
        artist = "Daniel Ljunggren"
        flavorText = "In Zendikar, today's grassland could be tomorrow's jungle, and hunting grounds change " +
            "as quickly as the weather."
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4edfbb5f-6cb4-4971-b159-ee5f875ba260.jpg"
    }
}
