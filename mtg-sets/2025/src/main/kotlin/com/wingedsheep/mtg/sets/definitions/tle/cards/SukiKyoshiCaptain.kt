package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SukiKyoshiCaptain = card("Suki, Kyoshi Captain") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Warrior Ally"
    power = 3
    toughness = 3
    oracleText = "Other Warriors you control get +1/+1.\n" +
        "{3}{W}: Attacking Warriors you control gain double strike until end of turn."

    staticAbility {
        ability = ModifyStats(
            1,
            1,
            GroupFilter(GameObjectFilter.Creature.withSubtype("Warrior").youControl().notSourceItself())
        )
    }

    activatedAbility {
        cost = Costs.Mana("{3}{W}")
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.withSubtype("Warrior").youControl().attacking()),
            Effects.GrantKeyword(Keyword.DOUBLE_STRIKE, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "85"
        artist = "Shiren"
        flavorText = "\"The silk thread symbolizes the brave blood that flows through our veins. The gold insignia represents the honor of the warrior's heart.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97f713ae-c70a-401c-ad10-323f1d7b8f47.jpg?1783904832"
    }
}
