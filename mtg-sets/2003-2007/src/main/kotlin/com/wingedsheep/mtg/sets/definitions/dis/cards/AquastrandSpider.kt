package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AquastrandSpider = card("Aquastrand Spider") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spider Mutant"
    power = 0
    toughness = 0
    oracleText = "Graft 2 (This creature enters with two +1/+1 counters on it. Whenever another creature enters, " +
        "you may move a +1/+1 counter from this creature onto it.)\n" +
        "{G}: Target creature with a +1/+1 counter on it gains reach until end of turn. (It can block " +
        "creatures with flying.)"

    replacementEffect(EntersWithCounters(counterType = CounterType.PLUS_ONE_PLUS_ONE, count = 2, selfOnly = true))

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature).enters()
        interveningIf = Conditions.SourceHasCounter(CounterType.PLUS_ONE_PLUS_ONE)
        effect = Effects.May(
            Effects.MoveCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.fixed(1), EffectTarget.Self, EffectTarget.TriggeringEntity)
        )
    }

    activatedAbility {
        cost = Costs.Mana("{G}")
        val t = target(TargetFilter.Creature.withCounter(CounterType.PLUS_ONE_PLUS_ONE))
        effect = Effects.GrantKeyword(Keyword.REACH, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "80"
        artist = "Dany Orizio"
        imageUri = "https://cards.scryfall.io/normal/front/5/9/59bec131-e34e-473b-8792-1a8d53a03fa6.jpg?1783943413"
    }
}
