package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val CatalystStone = card("Catalyst Stone") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Flashback costs you pay cost {2} less.\n" +
        "Flashback costs your opponents pay cost {2} more."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Any),
            modification = CostModification.ReduceGeneric(2),
            castUsing = Keyword.FLASHBACK
        )
    }

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.OpponentsCast(GameObjectFilter.Any),
            modification = CostModification.IncreaseGeneric(2),
            castUsing = Keyword.FLASHBACK
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "297"
        artist = "Tony Szczudlo"
        flavorText = "The gems' incandescence invades the dreams of all who see them."
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aaca85d4-b4c2-4adc-a0f9-26339bacfd92.jpg?1783945205"
    }
}
