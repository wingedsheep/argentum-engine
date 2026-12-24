package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SegmentedWurm = card("Segmented Wurm") {
    manaCost = "{3}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Creature — Wurm"
    power = 5
    toughness = 5
    oracleText = "Whenever this creature becomes the target of a spell or ability, put a -1/-1 counter on it."

    triggeredAbility {
        trigger = Triggers.self.becomesTarget()
        effect = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "269"
        artist = "Jeff Miracola"
        flavorText = "\"If only we could so easily leave behind those parts of ourselves that pain us.\"\n—Crovax"
        imageUri = "https://cards.scryfall.io/normal/front/1/8/18be7cfa-bf75-407d-b79f-2fec4b1aacf5.jpg?1783946609"
    }
}
