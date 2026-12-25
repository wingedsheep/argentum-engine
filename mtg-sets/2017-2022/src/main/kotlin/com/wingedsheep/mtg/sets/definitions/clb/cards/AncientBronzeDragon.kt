package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val AncientBronzeDragon = card("Ancient Bronze Dragon") {
    manaCost = "{5}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elder Dragon"
    power = 7
    toughness = 7
    oracleText = "Flying\n" +
        "Whenever this creature deals combat damage to a player, roll a d20. When you do, put X +1/+1 " +
        "counters on each of up to two target creatures, where X is the result."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.ReflexiveTrigger(
            action = Effects.RollDice(sides = 20, storeTotalAs = "rolled"),
            optional = false,
            reflexiveTargetRequirements = listOf(TargetObject(filter = TargetFilter.Creature, count = 2, minCount = 0)),
            reflexiveEffect = Effects.ForEachTarget(Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.storedNumber("rolled"), EffectTarget.ContextTarget(0)))
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "214"
        artist = "Johan Grenier"
        imageUri = "https://cards.scryfall.io/normal/front/7/8/781af4dd-9e3c-48af-80e9-b52c427d2120.jpg?1783922721"
    }
}
