package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheThing = card("The Thing") {
    manaCost = "{5}{G}"
    colorIdentity = "WURG"
    typeLine = "Legendary Creature — Human Hero"
    power = 5
    toughness = 5
    oracleText = "Trample\n" +
        "At the beginning of combat on your turn, if you've cast a noncreature spell this turn, put four " +
        "+1/+1 counters on The Thing.\n" +
        "Whenever The Thing attacks, you may pay {R}{G}{W}{U}. When you do, double the number of each kind " +
        "of counter on any number of target permanents you control."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        interveningIf = Conditions.YouCastSpellsThisTurn(1, GameObjectFilter.Noncreature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 4, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ReflexiveTrigger(
            action = Effects.PayMana("{R}{G}{W}{U}"),
            optional = true
        ) {
            targets(TargetFilter.Permanent.youControl(), unlimited = true, optional = true)
            effect = Effects.ForEachTarget(Effects.DoubleAllCounters(EffectTarget.ContextTarget(0)))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "4"
        artist = "Darius Zablockis"
        imageUri = "https://cards.scryfall.io/normal/front/b/a/ba5167e4-27b1-4f55-8282-7b5bd6de611a.jpg?1783903304"
    }
}
