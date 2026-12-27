package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val OkinaNightwatch = card("Okina Nightwatch") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Monk"
    power = 4
    toughness = 3
    oracleText = "As long as you have more cards in hand than each opponent, this creature gets +3/+3."

    staticAbility {
        condition = Conditions.CompareAmounts(
            DynamicAmounts.cardsInYourHand(), ComparisonOperator.GT,
            DynamicAmounts.greatestAmongPlayers(DynamicAmounts.cardsInYourHand(), Player.EachOpponent)
        )
        ability = ModifyStats(3, 3, GroupFilter.source())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "140"
        artist = "Heather Hudson"
        flavorText = "Only the most skilled budoka could protect the Okina Shrine. Only the best of these protectors took the night watch."
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2eea50b1-ba6e-4c57-9b49-488b883be638.jpg?1783944138"
    }
}
