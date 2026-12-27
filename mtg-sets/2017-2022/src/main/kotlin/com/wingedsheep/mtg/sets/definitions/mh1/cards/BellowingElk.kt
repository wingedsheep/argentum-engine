package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val BellowingElk = card("Bellowing Elk") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elk"
    power = 4
    toughness = 2
    oracleText = "As long as you had another creature enter the battlefield under your control this turn, this creature has trample and indestructible."

    val anotherEntered = Conditions.CompareAmounts(
        DynamicAmounts.permanentsEnteredUnderControlThisTurn(GameObjectFilter.Creature, excludeSource = true),
        ComparisonOperator.GTE, 1
    )

    staticAbility {
        condition = anotherEntered
        ability = GrantKeyword(Keyword.TRAMPLE, GroupFilter.source())
    }

    staticAbility {
        condition = anotherEntered
        ability = GrantKeyword(Keyword.INDESTRUCTIBLE, GroupFilter.source())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "157"
        artist = "Lucas Graciano"
        flavorText = "\"Their two-tone vocalization contains a whistle and a roar. Both mean get away.\"\n—Vivien Reid"
        imageUri = "https://cards.scryfall.io/normal/front/c/e/cec6cf54-79ff-44e8-af83-786fd72867dd.jpg?1783933099"
        ruling("2019-06-14", "Bellowing Elk’s effect checks each turn whether it applies during that turn. It doesn’t check only during the turn it enters the battlefield.")
        ruling("2019-06-14", "Bellowing Elk’s effect applies even if the other creature entered the battlefield under your control before Bellowing Elk entered the battlefield, and it continues to apply even if that creature leaves the battlefield.")
    }
}
