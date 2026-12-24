package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ShipwreckPatrol = card("Shipwreck Patrol") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Warrior"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, tap target creature an opponent controls and put a stun counter on it. " +
        "(If a permanent with a stun counter would become untapped, remove one from it instead.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.Tap(t) then Effects.AddCounters(CounterType.STUN, 1, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "638"
        artist = "Eilene Cherie"
        flavorText = "\"The currents are treacherous here, and we know them all.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9d9d1ed2-49fa-4974-b88f-c996c1b7de5b.jpg?1783903071"
    }
}
