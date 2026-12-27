package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SawtoothThresher = card("Sawtooth Thresher") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 1
    toughness = 1
    oracleText = "Sunburst (This creature enters with a +1/+1 counter on it for each color of mana spent to cast it.)\n" +
        "Remove two +1/+1 counters from this creature: It gets +4/+4 until end of turn."

    keywords(Keyword.SUNBURST)

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE, 2)
        effect = Effects.ModifyStats(4, 4, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "149"
        artist = "Alan Pollack"
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3c36de4a-807d-471d-ba59-0462d7bb028a.jpg?1783944375"
    }
}
