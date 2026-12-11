package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanBlockAdditionalForCreatureGroup
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * High Ground
 * {W}
 * Enchantment
 * Each creature you control can block an additional creature each combat.
 */
val HighGround = card("High Ground") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Each creature you control can block an additional creature each combat."

    staticAbility {
        ability = CanBlockAdditionalForCreatureGroup(
            count = 1,
            filter = GroupFilter.AllCreaturesYouControl
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "7"
        artist = "rk post"
        flavorText = "In war, as in society, position is everything."
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1c5239dc-f51b-48c0-91a2-ed6551aaff32.jpg?1783946532"
    }
}
