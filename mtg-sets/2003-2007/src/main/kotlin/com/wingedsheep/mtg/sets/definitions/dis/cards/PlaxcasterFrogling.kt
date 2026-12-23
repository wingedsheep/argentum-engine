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

val PlaxcasterFrogling = card("Plaxcaster Frogling") {
    manaCost = "{1}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Creature — Frog Mutant"
    power = 0
    toughness = 0
    oracleText = "Graft 3 (This creature enters with three +1/+1 counters on it. Whenever another creature enters, " +
        "you may move a +1/+1 counter from this creature onto it.)\n" +
        "{2}: Target creature with a +1/+1 counter on it gains shroud until end of turn. (It can't be the " +
        "target of spells or abilities.)"

    replacementEffect(EntersWithCounters(counterType = CounterType.PLUS_ONE_PLUS_ONE, count = 3, selfOnly = true))

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature).enters()
        interveningIf = Conditions.SourceHasCounter(CounterType.PLUS_ONE_PLUS_ONE)
        effect = Effects.May(
            Effects.MoveCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.fixed(1), EffectTarget.Self, EffectTarget.TriggeringEntity)
        )
    }

    activatedAbility {
        cost = Costs.Mana("{2}")
        val t = target(TargetFilter.Creature.withCounter(CounterType.PLUS_ONE_PLUS_ONE))
        effect = Effects.GrantKeyword(Keyword.SHROUD, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "123"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/6/4/64bb1946-8057-4a31-9de7-4bd1a9845165.jpg?1783943398"
    }
}
