package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostGating
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val DefenseGrid = card("Defense Grid") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Each spell costs {3} more to cast except during its controller's turn."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.AnyCaster(GameObjectFilter.Any),
            modification = CostModification.IncreaseGeneric(3),
            gating = CostGating.OnlyIf(Conditions.IsNotYourTurn, conditionFromCaster = true)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "125"
        artist = "Mark Tedin"
        flavorText = "\"We've managed to keep the goblins in their assigned areas, but there's little we can do about the smell.\"\n—Whip Tongue, viashino technician"
        imageUri = "https://cards.scryfall.io/normal/front/5/c/5c2592c9-7e64-40c1-a9cb-c0994094a1e0.jpg?1783946224"
        ruling("2006-05-01", "In Two-Headed Giant, spells don't cost extra on your own turn.")
        ruling("2004-10-04", "The additional cost can be reduced by effects that reduce costs, such as Sapphire Medallion.")
    }
}
