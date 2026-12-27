package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val KagemaroFirstToSuffer = card("Kagemaro, First to Suffer") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Demon Spirit"
    oracleText = "Kagemaro's power and toughness are each equal to the number of cards in your hand.\n" +
        "{B}, Sacrifice Kagemaro: All creatures get -X/-X until end of turn, where X is the number of cards in your hand."

    dynamicStats(DynamicAmounts.cardsInYourHand())

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.SacrificeSelf)
        val penalty = 0 - DynamicAmounts.cardsInYourHand()
        effect = Patterns.Group.modifyStatsForAll(penalty, penalty, GroupFilter.AllCreatures)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "73"
        artist = "Adam Rex"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/752f8672-1c37-4ab2-b290-fe3147784475.jpg?1783944155"
        ruling("2005-06-01", "The value of X is determined as the ability resolves.")
    }
}
