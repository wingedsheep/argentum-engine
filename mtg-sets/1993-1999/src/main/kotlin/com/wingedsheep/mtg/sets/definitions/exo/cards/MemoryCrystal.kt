package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val MemoryCrystal = card("Memory Crystal") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Buyback costs cost {2} less."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.AnyCaster(GameObjectFilter.Any),
            modification = CostModification.ReduceGeneric(2),
            optionalCost = ChoiceSlot.BOUGHT_BACK
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "134"
        artist = "Michael Sutfin"
        flavorText = "Hues of recollection flicker like facets of a gem."
        imageUri = "https://cards.scryfall.io/normal/front/c/7/c786ea5b-52ad-4d1b-855e-ce6d0b9af67e.jpg?1783946500"
        ruling("2004-10-04", "Can’t reduce the cost below zero.")
        ruling("2004-10-04", "Does not apply to other parts of the cost.")
        ruling("2004-10-04", "Only affects generic mana portions of Buyback costs.")
        ruling("2004-10-04", "It applies to all players.")
        ruling("2004-10-04", "The ability is not optional.")
    }
}
