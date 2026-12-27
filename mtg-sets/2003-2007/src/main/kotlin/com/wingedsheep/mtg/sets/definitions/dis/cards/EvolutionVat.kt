package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EvolutionVat = card("Evolution Vat") {
    manaCost = "{3}"
    colorIdentity = "UG"
    typeLine = "Artifact"
    oracleText = "{3}, {T}: Tap target creature and put a +1/+1 counter on it. Until end of turn, that creature " +
        "gains \"{2}{G}{U}: Double the number of +1/+1 counters on this creature.\""

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        val creature = target(TargetFilter.Creature)
        effect = Effects.Tap(creature) then
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, creature) then
            Effects.GrantActivatedAbility(
                ability = grantedActivatedAbility {
                    cost = Costs.Mana("{2}{G}{U}")
                    effect = Effects.DoubleCounters(CounterType.PLUS_ONE_PLUS_ONE, EffectTarget.Self)
                },
                target = creature,
                duration = Duration.EndOfTurn
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "161"
        artist = "John Avon"
        flavorText = "The vats are self-contained worlds, bubbling and churning with unnatural speed, boiling down " +
            "eons of change into moments."
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4ed874e4-87ca-41f0-af0a-a803194d78c9.jpg?1783943382"
    }
}
