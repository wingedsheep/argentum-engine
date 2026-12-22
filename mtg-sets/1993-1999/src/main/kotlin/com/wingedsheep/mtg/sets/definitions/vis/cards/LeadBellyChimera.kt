package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val LeadBellyChimera = card("Lead-Belly Chimera") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Chimera"
    power = 2
    toughness = 2
    oracleText = "Trample\n" +
        "Sacrifice this creature: Put a +2/+2 counter on target Chimera creature. It gains trample. (This " +
        "effect lasts indefinitely.)"

    keywords(Keyword.TRAMPLE)

    activatedAbility {
        cost = Costs.SacrificeSelf
        val chimera = target(TargetFilter.Creature.withSubtype(Subtype.CHIMERA))
        effect = Effects.AddCounters(CounterType.PLUS_TWO_PLUS_TWO, 1, chimera) then
            Effects.GrantKeyword(Keyword.TRAMPLE, chimera, Duration.Permanent)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "148"
        artist = "Mike Dringenberg"
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5d89b377-80d2-42a0-b84e-a455a72ed9fe.jpg?1783946974"
    }
}
