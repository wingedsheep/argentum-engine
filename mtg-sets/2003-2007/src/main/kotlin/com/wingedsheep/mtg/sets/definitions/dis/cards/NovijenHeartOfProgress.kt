package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NovijenHeartOfProgress = card("Novijen, Heart of Progress") {
    colorIdentity = "UG"
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n" +
        "{G}{U}, {T}: Put a +1/+1 counter on each creature that entered this turn."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G}{U}"), Costs.Tap)
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.enteredThisTurn()),
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "175"
        artist = "Martina Pilcerova"
        flavorText = "\"The unnatural pressures of life in this city are best withstood by lifeforms that adapt with unnatural swiftness.\"\n—Momir Vig"
        imageUri = "https://cards.scryfall.io/normal/front/e/d/ed595b59-b5c7-4335-a3c4-1c24c5a9cba2.jpg?1783943376"
        ruling("2006-05-01", "The second ability puts a counter on each applicable creature regardless of who controls it.")
    }
}
