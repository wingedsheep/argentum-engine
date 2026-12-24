package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AgelessEntity = card("Ageless Entity") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elemental"
    power = 4
    toughness = 4
    oracleText = "Whenever you gain life, put that many +1/+1 counters on this creature."

    triggeredAbility {
        trigger = Triggers.you.gainsLife()
        effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.triggerLifeGained(), EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "73"
        artist = "Jeff Miracola"
        flavorText = "Tel-Jilad's sworn protectors are the trolls, yet more fearsome protectors were created by the Tangle itself."
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f2d9b77b-d775-4546-91c8-df438a1d8dbe.jpg?1783944436"
    }
}
