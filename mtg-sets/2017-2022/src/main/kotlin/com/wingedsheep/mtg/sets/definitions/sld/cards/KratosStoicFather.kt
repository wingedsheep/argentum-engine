package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KratosStoicFather = card("Kratos, Stoic Father") {
    manaCost = "{2}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — God Warrior"
    power = 4
    toughness = 4
    oracleText = "Whenever you attack with one or more Gods and whenever a God dies, you get an experience counter.\n" +
        "At the beginning of your end step, put a number of +1/+1 counters on target creature equal to the number of experience counters you have.\n" +
        "Partner—Father & son (You can have two commanders if both have this ability.)"

    triggeredAbility {
        trigger = Triggers.you.attacks(with = GameObjectFilter.Creature.withSubtype("God"))
        effect = Effects.AddCounters(CounterType.EXPERIENCE, 1, EffectTarget.Controller)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("God")).dies()
        effect = Effects.AddCounters(CounterType.EXPERIENCE, 1, EffectTarget.Controller)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        val creature = target(TargetFilter.Creature)
        effect = Effects.AddDynamicCounters(
            CounterType.PLUS_ONE_PLUS_ONE,
            DynamicAmounts.playerCounterCount(CounterType.EXPERIENCE),
            creature
        )
    }

    keywordAbility(KeywordAbility.partnerNamed("Father & son"))

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2213"
        artist = "Nathaniel Himawan"
        imageUri = "https://cards.scryfall.io/normal/front/7/7/77dcd29e-d0d5-474f-a05b-768ccf6b6293.jpg?1783905130"
    }
}
