package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AttackTax
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NilsDisciplineEnforcer = card("Nils, Discipline Enforcer") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Cleric"
    power = 2
    toughness = 2
    oracleText = "At the beginning of your end step, for each player, put a +1/+1 counter on up to one target " +
        "creature that player controls.\n" +
        "Each creature with one or more counters on it can't attack you or planeswalkers you control " +
        "unless its controller pays {X}, where X is the number of counters on that creature."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        targets(
            TargetFilter.Creature,
            optional = true,
            dynamicMaxCount = DynamicAmounts.playerCount(Player.Each),
            differentControllers = true,
        )
        effect = Effects.ForEachTarget(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.ContextTarget(0)))
    }

    staticAbility {
        ability = AttackTax(
            amountPerAttacker = DynamicAmounts.countersOn(EffectTarget.IterationEntity, null),
            coversPlaneswalkers = true,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Magali Villeneuve"
        imageUri = "https://cards.scryfall.io/normal/front/8/7/873f5d0c-7fee-4921-90d3-379c483e2882.jpg?1783927610"
        ruling("2021-04-16", "All counters on a creature are considered when determining the value of X, not only +1/+1 counters.")
        ruling("2021-04-16", "For each player, choosing a target creature that player controls is optional.")
        ruling("2021-04-16", "Your opponents can choose not to pay to attack with a creature with one or more counters on it that attacks \"if able.\" If there's no other player or planeswalker to attack, the creature simply doesn't attack.")
    }
}
