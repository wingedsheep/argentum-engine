package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Magmasaur = card("Magmasaur") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental Dinosaur"
    power = 0
    toughness = 0
    oracleText = "This creature enters with five +1/+1 counters on it.\n" +
        "At the beginning of your upkeep, you may remove a +1/+1 counter from this creature. If you don't, " +
        "sacrifice this creature and it deals damage equal to the number of +1/+1 counters on it to each " +
        "creature without flying and each player."

    replacementEffect(EntersWithCounters(CounterType.PLUS_ONE_PLUS_ONE, 5, selfOnly = true))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.MayPay(
            cost = Effects.RemoveCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self),
            then = Effects.Nothing,
            otherwise = Effects.Pipeline {
                val damage = storeNumber(DynamicAmounts.countersOnSelf(CounterType.PLUS_ONE_PLUS_ONE))
                run(Effects.SacrificeTarget(EffectTarget.Self))
                run(Patterns.Group.dealDamageToAll(damage.amount, GroupFilter(GameObjectFilter.Creature.withoutKeyword(Keyword.FLYING))))
                run(Effects.ForEachPlayer(Player.Each, Effects.DealDamage(damage.amount, EffectTarget.Controller)))
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "188"
        artist = "Daniel Gelon"
        imageUri = "https://cards.scryfall.io/normal/front/4/8/48115601-fa00-4d33-8205-faac02997bb4.jpg?1783946628"
    }
}
