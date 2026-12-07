package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Madrush Cyclops
 * {1}{B}{R}{G}
 * Creature — Cyclops Warrior
 * 3/4
 * Creatures you control have haste.
 */
val MadrushCyclops = card("Madrush Cyclops") {
    manaCost = "{1}{B}{R}{G}"
    colorIdentity = "BGR"
    typeLine = "Creature — Cyclops Warrior"
    power = 3
    toughness = 4
    oracleText = "Creatures you control have haste."

    staticAbility {
        ability = GrantKeyword(
            keyword = Keyword.HASTE,
            filter = GroupFilter(GameObjectFilter.Creature.youControl()),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "119"
        artist = "Wayne Reynolds"
        flavorText = "Death comes in the blink of an eye."
        imageUri = "https://cards.scryfall.io/normal/front/2/1/21d4fd58-2052-4f97-b634-f89e2139d980.jpg"
    }
}
