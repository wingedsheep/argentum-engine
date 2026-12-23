package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val HauntingMisery = card("Haunting Misery") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, exile X creature cards from your graveyard.\n" +
        "Haunting Misery deals X damage to target player or planeswalker."

    additionalCost(Costs.additional.ExileVariableCards(minCount = 0, filter = GameObjectFilter.Creature))

    spell {
        val opponent = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(DynamicAmounts.additionalCostExiledCount(), opponent)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "71"
        artist = "Gary Leach"
        flavorText = "\"I am condemned without end.\"\n—Crovax"
        imageUri = "https://cards.scryfall.io/normal/front/9/3/939b83ba-8ba8-4b98-8a13-a037ba7805e9.jpg?1783946733"
    }
}
