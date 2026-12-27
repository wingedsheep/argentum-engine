package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Tranquilize = card("Tranquilize") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Tap target creature an opponent controls and put three stun counters on it. (If a permanent with a stun counter would become untapped, remove one from it instead.)"

    spell {
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.Tap(t) then Effects.AddCounters(CounterType.STUN, 3, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "284"
        artist = "Thanh Tuấn"
        flavorText = "A dead guard is evidence, a sleeping one a distraction."
        imageUri = "https://cards.scryfall.io/normal/front/6/0/60ad4bd6-c6a5-420f-8491-7696f9850a05.jpg?1783910896"
        ruling("2024-07-05", "You may target a creature that is already tapped with Tranquilize. If the target creature is already tapped as Tranquilize resolves, you will still put three stun counters on it.")
    }
}
