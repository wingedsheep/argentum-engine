package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SpittingHydra = card("Spitting Hydra") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Hydra"
    power = 0
    toughness = 0
    oracleText = "This creature enters with four +1/+1 counters on it.\n" +
        "{1}{R}, Remove a +1/+1 counter from this creature: It deals 1 damage to target creature."

    replacementEffect(EntersWithCounters(CounterType.PLUS_ONE_PLUS_ONE, 4, selfOnly = true))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{R}"), Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE))
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(1, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "99"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/3/8/38c25d65-16bd-4628-b6ec-9e5495818277.jpg?1783946553"
    }
}
