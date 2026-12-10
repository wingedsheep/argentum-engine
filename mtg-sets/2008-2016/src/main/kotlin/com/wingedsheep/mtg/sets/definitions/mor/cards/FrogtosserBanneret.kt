package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

/**
 * Frogtosser Banneret
 * {1}{B}
 * Creature — Goblin Rogue
 * 1/1
 *
 * Haste
 * Goblin spells and Rogue spells you cast cost {1} less to cast.
 *
 * Canonical printing (earliest real set: Morningtide). The Zendikar Rising Commander
 * reprint contributes only a [com.wingedsheep.sdk.model.Printing] row.
 */
val FrogtosserBanneret = card("Frogtosser Banneret") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Goblin Rogue"
    power = 1
    toughness = 1
    oracleText = "Haste\nGoblin spells and Rogue spells you cast cost {1} less to cast."

    keywords(Keyword.HASTE)

    staticAbility {
        // A spell qualifies if it has EITHER subtype — an OR over the two subtypes.
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(
                GameObjectFilter.Any.withAnySubtype("Goblin", "Rogue")
            ),
            modification = CostModification.ReduceGeneric(1),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "64"
        artist = "Ralph Horsley"
        flavorText = "The Frogtossers thread feathers, bones, and trophies from past raids into their standards, believing they fuel the warren with the anger of its victims."
        imageUri = "https://cards.scryfall.io/normal/front/7/8/78543dac-7367-429f-88a5-83cb803193ef.jpg?1783942792"
    }
}
