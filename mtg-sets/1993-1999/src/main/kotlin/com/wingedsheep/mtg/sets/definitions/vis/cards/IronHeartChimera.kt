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

val IronHeartChimera = card("Iron-Heart Chimera") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Chimera"
    power = 2
    toughness = 2
    oracleText = "Vigilance\n" +
        "Sacrifice this creature: Put a +2/+2 counter on target Chimera creature. It gains vigilance. " +
        "(This effect lasts indefinitely.)"

    keywords(Keyword.VIGILANCE)

    activatedAbility {
        cost = Costs.SacrificeSelf
        val chimera = target(TargetFilter.Creature.withSubtype(Subtype.CHIMERA))
        effect = Effects.AddCounters(CounterType.PLUS_TWO_PLUS_TWO, 1, chimera) then
            Effects.GrantKeyword(Keyword.VIGILANCE, chimera, Duration.Permanent)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "146"
        artist = "Mike Dringenberg"
        imageUri = "https://cards.scryfall.io/normal/front/5/8/5899a575-a97d-4850-b55c-22ad6900ba20.jpg?1783946974"
    }
}
