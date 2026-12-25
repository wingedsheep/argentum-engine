package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CattiBrieOfMithralHall = card("Catti-brie of Mithral Hall") {
    manaCost = "{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Human Archer"
    power = 2
    toughness = 2
    oracleText = "Reach, first strike\n" +
        "Whenever Catti-brie attacks, put a +1/+1 counter on it for each Equipment attached to it.\n" +
        "{1}, Remove all +1/+1 counters from Catti-brie: It deals X damage to target attacking or blocking " +
        "creature an opponent controls, where X is the number of counters removed this way."

    keywords(Keyword.REACH, Keyword.FIRST_STRIKE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.equipmentAttachedToSelf(), EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.RemoveAllCountersFromSelf(CounterType.PLUS_ONE_PLUS_ONE))
        val t = target(TargetFilter.AttackingOrBlockingCreature.opponentControls())
        effect = Effects.DealDamage(DynamicAmounts.countersRemovedAsCost(), t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "44"
        artist = "Lius Lasahido"
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d3626ede-6c69-4fd5-8de1-cf85f50cd435.jpg?1783926241"
        ruling("2021-07-23", "If Catti-brie of Mithral Hall has no counters, you can still activate the last ability. This won't deal any damage, but it will count as targeting something for abilities like that of Fey Steed.")
        ruling("2021-07-23", "If a blocking creature is destroyed due to damage dealt this way, the creature it was blocking is still considered blocked. Unless the attacking creature has trample, it won't deal any damage to the player or planeswalker it is attacking.")
    }
}
