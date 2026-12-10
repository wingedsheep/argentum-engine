package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

/**
 * Stonybrook Banneret
 * {1}{U}
 * Creature — Merfolk Wizard
 * 1/1
 *
 * Islandwalk
 * Merfolk spells and Wizard spells you cast cost {1} less to cast.
 *
 * Canonical printing (earliest real set: Morningtide). The LCC reprint
 * contributes only a [com.wingedsheep.sdk.model.Printing] row.
 */
val StonybrookBanneret = card("Stonybrook Banneret") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Wizard"
    power = 1
    toughness = 1
    oracleText = "Islandwalk (This creature can't be blocked as long as defending player controls an Island.)\n" +
        "Merfolk spells and Wizard spells you cast cost {1} less to cast."

    keywords(Keyword.ISLANDWALK)

    staticAbility {
        // A spell qualifies if it has EITHER subtype — an OR over the two subtypes.
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(
                GameObjectFilter.Any.withAnySubtype("Merfolk", "Wizard")
            ),
            modification = CostModification.ReduceGeneric(1),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "51"
        artist = "Ralph Horsley"
        flavorText = "Made from trout scales and crawfish whiskers, merrows' shimmering banners flash in the water like lightning."
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3e3e9c6c-e11a-4771-ae1a-3c13cc97e92e.jpg?1783942795"
    }
}
