package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.teamwork
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BeastMode = card("Beast Mode") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Teamwork 1 (As an additional cost to cast this spell, you may tap any number of creatures you " +
        "control with total power 1 or more.)\n" +
        "Target creature gets +2/+2 and gains trample until end of turn. Also put a +1/+1 counter on that " +
        "creature if this spell was cast using teamwork."

    teamwork(1)

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(2, 2, t) then Effects.GrantKeyword(Keyword.TRAMPLE, t) then
            Effects.If(Conditions.TeamworkWasPaid, Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "713"
        artist = "Rudy Siswanto"
        imageUri = "https://cards.scryfall.io/normal/front/3/9/39191f85-7698-487e-afad-07648a7cb695.jpg?1783903042"
    }
}
