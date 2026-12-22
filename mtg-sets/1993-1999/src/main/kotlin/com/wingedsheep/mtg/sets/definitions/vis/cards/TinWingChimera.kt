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

val TinWingChimera = card("Tin-Wing Chimera") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Chimera"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Sacrifice this creature: Put a +2/+2 counter on target Chimera creature. It gains flying. (This " +
        "effect lasts indefinitely.)"

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.SacrificeSelf
        val chimera = target(TargetFilter.Creature.withSubtype(Subtype.CHIMERA))
        effect = Effects.AddCounters(CounterType.PLUS_TWO_PLUS_TWO, 1, chimera) then
            Effects.GrantKeyword(Keyword.FLYING, chimera, Duration.Permanent)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "157"
        artist = "Mike Dringenberg"
        imageUri = "https://cards.scryfall.io/normal/front/3/3/3375dcc6-9399-48eb-9aa4-7b40c3686cc5.jpg?1783946972"
    }
}
