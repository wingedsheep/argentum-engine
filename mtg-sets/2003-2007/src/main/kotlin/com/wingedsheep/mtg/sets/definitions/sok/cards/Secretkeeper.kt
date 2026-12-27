package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val Secretkeeper = card("Secretkeeper") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 2
    oracleText = "As long as you have more cards in hand than each opponent, this creature gets +2/+2 and has flying."

    val active = Conditions.CompareAmounts(
        DynamicAmounts.cardsInYourHand(), ComparisonOperator.GT,
        DynamicAmounts.greatestAmongPlayers(DynamicAmounts.cardsInYourHand(), Player.EachOpponent)
    )

    staticAbility {
        condition = active
        ability = ModifyStats(2, 2, GroupFilter.source())
    }

    staticAbility {
        condition = active
        ability = GrantKeyword(Keyword.FLYING, GroupFilter.source())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "54"
        artist = "Ron Spencer"
        flavorText = "It is all the things that humanity was not meant to know."
        imageUri = "https://cards.scryfall.io/normal/front/0/3/03247e03-747a-462a-ad74-49ce02d20f13.jpg?1783944160"
    }
}
