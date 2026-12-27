package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.modular
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ArcboundJavelineer = card("Arcbound Javelineer") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Artifact Creature — Soldier"
    power = 0
    toughness = 1
    oracleText = "{T}, Remove X +1/+1 counters from this creature: It deals X damage to target attacking or blocking creature.\n" +
        "Modular 1 (This creature enters with a +1/+1 counter on it. When it dies, you may put its +1/+1 counters on target artifact creature.)"

    modular(1)

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.RemoveXCounters(counterType = CounterType.PLUS_ONE_PLUS_ONE, self = true))
        val x = target(TargetFilter.AttackingOrBlockingCreature)
        effect = Effects.DealDamage(DynamicAmounts.countersRemovedAsCost(), x)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "2"
        artist = "Eric Deschamps"
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fe4a2cb0-4129-451e-a946-a21ea646cc28.jpg?1783926897"
        ruling("2021-06-18", "If this creature gets enough -1/-1 counters put on it to cause it to go to the graveyard, modular will put a number of +1/+1 counters on the target artifact creature equal to the number of +1/+1 counters on this creature before it left the battlefield.")
        ruling("2021-06-18", "If this creature gets enough -1/-1 counters put on it to cause it to go to the graveyard, modular will put a number of +1/+1 counters on the target artifact creature equal to the number of +1/+1 counters on this creature before it left the battlefield.")
        ruling("2021-06-18", "If the target is illegal as the activated ability tries to resolve, perhaps because it was removed from combat, no damage will be dealt.")
    }
}
