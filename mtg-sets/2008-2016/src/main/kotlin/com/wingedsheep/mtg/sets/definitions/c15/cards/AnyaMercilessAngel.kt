package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val AnyaMercilessAngel = card("Anya, Merciless Angel") {
    manaCost = "{3}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Angel"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Anya gets +3/+3 for each opponent whose life total is less than half their starting life total.\n" +
        "As long as an opponent's life total is less than half their starting life total, Anya has " +
        "indestructible."

    keywords(Keyword.FLYING)

    val woundedOpponents = DynamicAmounts.countPlayersWith(
        Player.EachOpponent,
        Conditions.CompareAmounts(
            DynamicAmounts.lifeTotal(Player.You) * 2,
            ComparisonOperator.LT,
            DynamicAmounts.startingLifeTotal(),
        ),
    )
    val bonus = woundedOpponents * 3

    staticAbility {
        ability = GrantDynamicStats(GroupFilter.source(), bonus, bonus)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.INDESTRUCTIBLE, GroupFilter.source())
        condition = Conditions.CompareAmounts(woundedOpponents, ComparisonOperator.GT, 0)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "41"
        artist = "Alisa Lee"
        imageUri = "https://cards.scryfall.io/normal/front/6/6/6638891f-018f-4ae7-99ae-e45ee56f8cfa.jpg?1783938107"
        ruling("2015-11-04", "If a player's starting life total is odd (Commander Vanguard? Sweet.), half that player's life total will be a fraction, and that's okay. For example, if an opponent's starting life total is 41, half that number is 20 ½. If that player's life total is 20 or less, Anya will have indestructible.")
        ruling("2015-11-04", "Damage dealt to Anya is tracked even if Anya has indestructible. For example, if Anya is dealt what would be lethal damage and Anya loses indestructible (perhaps because each opponent's life total is too high), it will be destroyed the next time state-based actions are performed. However, the check for whether a creature dealt damage by a source with deathtouch is destroyed happens only the first time that state-based actions are performed after that damage-dealing event.")
        ruling("2015-11-04", "If damage is dealt to Anya and to your opponents at the same time, Anya may gain indestructible and/or extra toughness before state-based actions are checked. Similarly, if damage is dealt to Anya by a source with lifelink controlled by an opponent, Anya may lose indestructible and/or toughness before state-based actions are checked.")
    }
}
