package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val StunningShot = card("Stunning Shot") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Put two +1/+1 counters on up to one target creature you control. Tap up to one target creature an " +
        "opponent controls and put a stun counter on it. (If a permanent with a stun counter would become " +
        "untapped, remove one from it instead.)"

    spell {
        val ally = target(TargetFilter.CreatureYouControl, optional = true)
        val enemy = target(TargetFilter.CreatureOpponentControls, optional = true)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, ally) then
            Effects.Tap(enemy) then Effects.AddCounters(CounterType.STUN, 1, enemy)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "610"
        artist = "Taurin Clarke"
        imageUri = "https://cards.scryfall.io/normal/front/e/d/ed190f57-2061-4c47-860c-85554c576332.jpg?1783903080"
    }
}
