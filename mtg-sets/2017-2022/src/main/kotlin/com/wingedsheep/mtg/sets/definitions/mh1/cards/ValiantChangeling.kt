package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val ValiantChangeling = card("Valiant Changeling") {
    manaCost = "{5}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Shapeshifter"
    power = 3
    toughness = 3
    oracleText = "This spell costs {1} less to cast for each creature type among creatures you control. This effect " +
        "can't reduce the amount of mana this spell costs by more than {5}.\n" +
        "Changeling (This card is every creature type.)\n" +
        "Double strike"

    keywords(Keyword.CHANGELING, Keyword.DOUBLE_STRIKE)

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(CostReductionSource.Dynamic(DynamicAmounts.min(DynamicAmounts.creatureTypesAmong(), DynamicAmounts.fixed(5))))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "34"
        artist = "Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ad9fadff-a506-4546-b994-71e9e971b44e.jpg?1783933152"
    }
}
