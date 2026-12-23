package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShieldSphere = card("Shield Sphere") {
    manaCost = "{0}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Wall"
    power = 0
    toughness = 6
    oracleText = "Defender\n" +
        "Whenever this creature blocks, put a -0/-1 counter on it."

    keywords(Keyword.DEFENDER)

    triggeredAbility {
        trigger = Triggers.self.blocks()
        effect = Effects.AddCounters(CounterType.MINUS_ZERO_MINUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "129"
        artist = "Alan Rabinowitz"
        flavorText = "\"My Soldiers know that they need never fear for their protection.\"\n—King Darien of Kjeldor"
        imageUri = "https://cards.scryfall.io/normal/front/1/7/1730d219-a28f-4930-8088-4cfcb627f157.jpg?1783947160"
    }
}
