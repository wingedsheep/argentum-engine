package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Solarion = card("Solarion") {
    manaCost = "{7}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 0
    toughness = 0
    oracleText = "Sunburst (This creature enters with a +1/+1 counter on it for each color of mana spent to cast it.)\n" +
        "{T}: Double the number of +1/+1 counters on this creature."

    keywords(Keyword.SUNBURST)

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.DoubleCounters(target = EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "153"
        artist = "Jim Murray"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/9070dd3e-7600-493e-84b9-931ac92f44bc.jpg?1783944373"
        ruling("2004-12-01", "“Double” has its normal English meaning. If Solarion had three +1/+1 counters on it, it would end up with six +1/+1 counters on it.")
    }
}
