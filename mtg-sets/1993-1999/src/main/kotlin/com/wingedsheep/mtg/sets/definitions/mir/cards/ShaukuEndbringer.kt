package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShaukuEndbringer = card("Shauku, Endbringer") {
    manaCost = "{5}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Vampire"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "Shauku can't attack if there's another creature on the battlefield.\n" +
        "At the beginning of your upkeep, you lose 3 life.\n" +
        "{T}: Exile target creature and put a +1/+1 counter on Shauku."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = CantAttack()
        condition = Conditions.CompareAmounts(
            DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature, excludeSelf = true).count(),
            ComparisonOperator.GT, 0
        )
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.LoseLife(3, EffectTarget.Controller)
    }

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature)
        effect = Effects.Exile(t) then Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "142"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/0/6/06d94b21-7568-4e5c-a8ec-ff5bb48a4f36.jpg?1783947088"
    }
}
