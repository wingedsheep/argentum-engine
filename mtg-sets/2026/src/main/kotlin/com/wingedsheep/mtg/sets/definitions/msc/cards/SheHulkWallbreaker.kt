package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SheHulkWallbreaker = card("She-Hulk, Wallbreaker") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Gamma Hero"
    power = 5
    toughness = 5
    oracleText = "Trample\n" +
        "Other Heroes you control have trample.\n" +
        "Whenever a Hero you control becomes blocked, put a +1/+1 counter on that Hero for each creature " +
        "blocking it."

    keywords(Keyword.TRAMPLE)

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Hero"), excludeSelf = true))
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().withSubtype("Hero")).becomesBlocked()
        effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.numberOfBlockers(), EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "60"
        artist = "Julia Vasilyeva"
        flavorText = "\"Knock knock!\""
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8c57fb16-f4a3-437c-be27-d1c00a2be01e.jpg?1783903280"
    }
}
