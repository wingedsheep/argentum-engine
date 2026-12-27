package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val MeishinTheMindCage = card("Meishin, the Mind Cage") {
    manaCost = "{4}{U}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Enchantment"
    oracleText = "All creatures get -X/-0, where X is the number of cards in your hand."

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.AllCreatures,
            powerBonus = 0 - DynamicAmounts.cardsInYourHand(),
            toughnessBonus = DynamicAmounts.fixed(0)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "44"
        artist = "Thomas Gianni"
        flavorText = "It's dangerous indeed to be lost in someone else's thoughts."
        imageUri = "https://cards.scryfall.io/normal/front/7/0/70efc52b-7852-44c4-9825-d5e1bd796160.jpg?1783944162"
    }
}
