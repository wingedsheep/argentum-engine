package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

/**
 * Bosk Banneret
 * {1}{G}
 * Creature — Treefolk Shaman
 * 1/3
 *
 * Treefolk spells and Shaman spells you cast cost {1} less to cast.
 */
val BoskBanneret = card("Bosk Banneret") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Treefolk Shaman"
    power = 1
    toughness = 3
    oracleText = "Treefolk spells and Shaman spells you cast cost {1} less to cast."

    staticAbility {
        // A spell qualifies if it has EITHER subtype — an OR over the two subtypes.
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(
                GameObjectFilter.Any.withAnySubtype("Treefolk", "Shaman")
            ),
            modification = CostModification.ReduceGeneric(1),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "114"
        artist = "Ralph Horsley"
        flavorText = "Deep in a murmuring bosk, where the trees' memories span centuries, the simple banner of green and copper signifies an elder whose rings number more than a faerie's days."
        imageUri = "https://cards.scryfall.io/normal/front/2/0/203f41a7-ecf5-4757-9162-01ffd2a42ee9.jpg?1783942781"
    }
}
