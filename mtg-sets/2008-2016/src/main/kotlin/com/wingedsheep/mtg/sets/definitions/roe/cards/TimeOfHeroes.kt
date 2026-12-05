package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Time of Heroes
 * {1}{W}
 * Enchantment
 *
 * Each creature you control with a level counter on it gets +2/+2.
 */
val TimeOfHeroes = card("Time of Heroes") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Each creature you control with a level counter on it gets +2/+2."

    staticAbility {
        ability = ModifyStats(
            2, 2,
            GroupFilter(GameObjectFilter.Creature.youControl().withCounter(CounterType.LEVEL)),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "49"
        artist = "Kekai Kotaki"
        flavorText = "No one spoke. There was no need. The threat of the Eldrazi presented a simple choice: " +
            "lay down your weapons and die for nothing, or hold them fast and die for something."
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9f70224d-e723-436d-8493-dcec5049f1a0.jpg?1783942001"
    }
}
