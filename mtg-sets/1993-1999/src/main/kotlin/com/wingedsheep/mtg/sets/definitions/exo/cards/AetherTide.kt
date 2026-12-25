package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AetherTide = card("Aether Tide") {
    manaCost = "{X}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, discard X creature cards.\n" +
        "Return X target creatures to their owners' hands."

    additionalCost(Costs.additional.DiscardVariableCards(filter = GameObjectFilter.Creature))

    spell {
        val chosen = targets(TargetFilter.Creature, exactly = DynamicAmounts.xValue())
        effect = Effects.ForEachTargetOf(chosen, Effects.ReturnToHand(EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "27"
        artist = "Andrew Robinson"
        flavorText = "The tide of magic brought them here. Now it would take them home."
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9aab7526-5825-4f31-92ff-be25ab5af2f5.jpg?1783946526"
    }
}
