package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BessSoulNourisher = card("Bess, Soul Nourisher") {
    manaCost = "{1}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Human Citizen"
    power = 1
    toughness = 1
    oracleText = "Whenever one or more other creatures you control with base power and toughness 1/1 enter, put a " +
        "+1/+1 counter on Bess.\n" +
        "Whenever Bess attacks, each other creature you control with base power and toughness 1/1 gets " +
        "+X/+X until end of turn, where X is the number of +1/+1 counters on Bess."

    triggeredAbility {
        trigger = Triggers.oneOrMoreOther(GameObjectFilter.Creature.youControl().basePower(1).baseToughness(1)).enter()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.youControl().basePower(1).baseToughness(1), excludeSelf = true), Effects.ModifyStats(DynamicAmounts.countersOnSelf(CounterType.PLUS_ONE_PLUS_ONE), DynamicAmounts.countersOnSelf(CounterType.PLUS_ONE_PLUS_ONE), EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "67"
        artist = "Leonardo Santanna"
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d96c33f5-f891-44bc-8ae1-11bc6f6544b6.jpg?1783923351"
        ruling("2022-04-29", "Normally, a creature's base power and toughness are the power and toughness printed on the card or, for a token, the power and toughness set by the effect that created it. If another effect sets a creature's power and toughness to specific numbers or values, those become its base power and toughness. If an effect modifies a creature's power and/or toughness without setting them, that is not included when determining its base power and toughness.")
        ruling("2022-04-29", "Some creatures have base power and toughness 0/0 and an ability that gives them a bonus based on some criteria. Those are not characteristic-defining abilities, and that ability doesn't change its base power and toughness.")
        ruling("2022-04-29", "If a creature has a characteristic-defining ability that sets its power and toughness, indicated with a */* or similar in the power and toughness box, that ability is taken into account when determining its base power and toughness.")
    }
}
