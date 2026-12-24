package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HavocEater = card("Havoc Eater") {
    manaCost = "{5}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "When this creature enters, for each opponent, goad up to one target creature that opponent " +
        "controls. Put X +1/+1 counters on this creature, where X is the total power of creatures goaded " +
        "this way."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        targets(TargetFilter.CreatureOpponentControls, unlimited = true, differentControllers = true)
        effect = Effects.Pipeline {
            val goaded = forEachInCollectionAccumulating(gather(CardSource.ChosenTargets)) {
                goad(EffectTarget.IterationEntity)
            }
            run(Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.powerSumOf(goaded), EffectTarget.Self))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "31"
        artist = "David Szabo"
        imageUri = "https://cards.scryfall.io/normal/front/1/7/17054e75-d801-4962-83c1-0b52e7b65f66.jpg?1783913044"
    }
}
