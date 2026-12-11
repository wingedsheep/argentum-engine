package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Mosquito Guard
 * {W}
 * Creature — Kithkin Soldier
 * 1/1
 *
 * First strike
 * Reinforce 1—{1}{W} ({1}{W}, Discard this card: Put a +1/+1 counter on target creature.)
 */
val MosquitoGuard = card("Mosquito Guard") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kithkin Soldier"
    power = 1
    toughness = 1
    oracleText = "First strike\n" +
        "Reinforce 1—{1}{W} ({1}{W}, Discard this card: Put a +1/+1 counter on target creature.)"

    keywords(Keyword.FIRST_STRIKE)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{W}"), Costs.DiscardSelf)
        activateFromZone = Zone.HAND
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
        description = "Reinforce 1—{1}{W}: Put a +1/+1 counter on target creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "18"
        artist = "Randy Gallegos"
        flavorText = "His aim is as sure as a mosquito's sting, but with none of the warning."
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e5bca35-5098-4100-815b-de141c82eb6a.jpg?1783942803"
    }
}
