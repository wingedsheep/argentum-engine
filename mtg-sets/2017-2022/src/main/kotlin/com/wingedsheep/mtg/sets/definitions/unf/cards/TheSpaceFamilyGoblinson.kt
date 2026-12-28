package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheSpaceFamilyGoblinson = card("The Space Family Goblinson") {
    manaCost = "{2}{R}{G}"
    colorIdentity = "GR"
    typeLine = "Legendary Creature — Goblin Guest"
    power = 1
    toughness = 1
    oracleText = "The Space Family Goblinson has trample as long as you've rolled three or more dice this turn.\n" +
        "Whenever you roll a die, put a +1/+1 counter on The Space Family Goblinson."

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantKeyword(Keyword.TRAMPLE, Filters.Self),
            condition = Conditions.CompareAmounts(DynamicAmounts.diceRolledThisTurn(), ComparisonOperator.GTE, 3)
        )
    }

    triggeredAbility {
        trigger = Triggers.you.rollsDie()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "179"
        artist = "Armand Baltazar"
        flavorText = "The goblin word for \"vacation\" translates roughly to \"a battered landscape of noise and violence.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/6/26177224-3c0e-4081-8468-3cd9981ddb0a.jpg?1783920537"
        ruling("2022-10-07", "If you roll more than one die at a time, however, that does count as multiple die rolls.")
        ruling("2022-10-07", "Remember that if a die is rerolled, that counts only as a single roll. The original roll doesn’t count. Similarly, any die roll that’s ignored doesn’t count.")
    }
}
