package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

/**
 * Locket of Yesterdays
 * {1}
 * Artifact
 * Spells you cast cost {1} less to cast for each card with the same name as that spell in your
 * graveyard.
 */
val LocketOfYesterdays = card("Locket of Yesterdays") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Spells you cast cost {1} less to cast for each card with the same name as that " +
        "spell in your graveyard."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Any),
            modification = CostModification.ReduceGenericBy(
                CostReductionSource.CardsInGraveyardSharingNameWithSpell()
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "258"
        artist = "Dany Orizio"
        flavorText = "Every hour, at the turning of the glass, its owner had whispered to the locket, " +
            "seeding it with secrets. This would be her legacy, her memory, if the rifts should take her."
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b316f198-4465-4fb5-a7a6-a92bf8eae8c1.jpg?1783943198"
        ruling(
            "2006-09-25",
            "Locket of Yesterdays reduces only the amount of mana you need to pay to cast a spell. " +
                "The spell's mana cost and mana value are not affected."
        )
        ruling(
            "2006-09-25",
            "Colored costs can't be reduced by this effect. For example, a spell that costs {2}{R} " +
                "can't be reduced by more than {2}."
        )
        ruling(
            "2006-09-25",
            "The spell being cast doesn't reduce its own cost, even if you're casting it from a " +
                "graveyard. At the time the cost is reduced, the spell is on the stack."
        )
    }
}
