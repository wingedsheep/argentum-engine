package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.DynamicAmount

val BhaalLordOfMurder = card("Bhaal, Lord of Murder") {
    manaCost = "{2}{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Legendary Creature — God"
    power = 4
    toughness = 4
    oracleText = "As long as your life total is less than or equal to half your starting life total, Bhaal has " +
        "indestructible.\n" +
        "Whenever another nontoken creature you control dies, put a +1/+1 counter on target creature and " +
        "goad it."

    staticAbility {
        ability = GrantKeyword(Keyword.INDESTRUCTIBLE, GroupFilter.source())
        condition = Conditions.CompareAmounts(DynamicAmount.Add(DynamicAmounts.lifeTotal(Player.You), DynamicAmounts.lifeTotal(Player.You)), ComparisonOperator.LTE, DynamicAmounts.startingLifeTotal())
    }

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl().nontoken()).dies()
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t) then Effects.Goad(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "268"
        artist = "Peter Polach"
        imageUri = "https://cards.scryfall.io/normal/front/8/8/88b11da8-f9af-4ef3-9bc2-c28f0a8a5dd1.jpg?1783922696"
        ruling("2022-06-10", "If Bhaal, Lord of Murder is dealt lethal damage at the same time that its controller's life total is reduced to less than or equal to half their starting life total, Bhaal will have indestructible at the time state-based actions are performed and survive.")
    }
}
