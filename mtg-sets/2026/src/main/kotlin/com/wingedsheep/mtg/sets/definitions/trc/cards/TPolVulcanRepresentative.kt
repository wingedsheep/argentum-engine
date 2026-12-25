package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TPolVulcanRepresentative = card("T'Pol, Vulcan Representative") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Vulcan Scientist"
    power = 4
    toughness = 3
    oracleText = "When T'Pol enters, tap target creature an opponent controls and put two stun counters on it. (If " +
        "a permanent with a stun counter would become untapped, remove one from it instead.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.Tap(t) then Effects.AddCounters(CounterType.STUN, 2, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "151"
        artist = "Kieran Yanner"
        flavorText = "\"Humans needed the help of the Vulcans when they discovered warp drive. That need hasn't changed.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/8/686a0be0-9374-4454-8bc6-a1bcec95df40.jpg?1785981082"
    }
}
