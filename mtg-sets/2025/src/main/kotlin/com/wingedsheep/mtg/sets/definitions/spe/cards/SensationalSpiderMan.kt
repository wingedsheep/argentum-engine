package com.wingedsheep.mtg.sets.definitions.spe.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SensationalSpiderMan = card("Sensational Spider-Man") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "UW"
    typeLine = "Legendary Creature — Spider Human Hero"
    power = 3
    toughness = 3
    oracleText = "Whenever Sensational Spider-Man attacks, tap target creature defending player controls and put a stun counter on it. Then you may remove up to three stun counters from among all permanents. Draw cards equal to the number of stun counters removed this way."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.Creature.defendingPlayerControls())
        effect = Effects.Tap(t) then Effects.AddCounters(CounterType.STUN, 1, t) then
            Effects.RemoveCountersFromAmong(CounterType.STUN, GameObjectFilter.Permanent, "removed", maxTotal = 3) then
            Effects.DrawCards(DynamicAmounts.storedNumber("removed"))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Dan Dos Santos"
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a938fa9-cba2-4773-9be9-db1e37aa001f.jpg?1783905366"
        ruling("2025-09-19", "You may remove stun counters from permanents you control as well as ones your opponents control.")
        ruling("2025-09-19", "The stun counters don't need to be removed from the same permanent. For example, if an opponent controls three permanents that each have two stun counters on them, you could remove one stun counter from each of those permanents.")
        ruling("2025-09-19", "One or more stun counters on a permanent create a single replacement effect that stops the permanent from untapping. That effect is \"If a permanent with a stun counter on it would become untapped, instead remove a stun counter from it.\"")
    }
}
