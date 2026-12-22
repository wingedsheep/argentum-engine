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

val BrassTalonChimera = card("Brass-Talon Chimera") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Chimera"
    power = 2
    toughness = 2
    oracleText = "First strike\n" +
        "Sacrifice this creature: Put a +2/+2 counter on target Chimera creature. It gains first strike. " +
        "(This effect lasts indefinitely.)"

    keywords(Keyword.FIRST_STRIKE)

    activatedAbility {
        cost = Costs.SacrificeSelf
        val chimera = target(TargetFilter.Creature.withSubtype(Subtype.CHIMERA))
        effect = Effects.AddCounters(CounterType.PLUS_TWO_PLUS_TWO, 1, chimera) then
            Effects.GrantKeyword(Keyword.FIRST_STRIKE, chimera, Duration.Permanent)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "142"
        artist = "Mike Dringenberg"
        imageUri = "https://cards.scryfall.io/normal/front/2/0/200c9655-e51c-4b63-96cf-7f3fba3ec75c.jpg?1783946975"
    }
}
