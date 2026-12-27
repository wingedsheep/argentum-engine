package com.wingedsheep.mtg.sets.definitions.rex.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CompySwarm = card("Compy Swarm") {
    manaCost = "{1}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Creature — Dinosaur"
    power = 2
    toughness = 2
    oracleText = "At the beginning of your end step, if a creature died this turn, create a tapped token that's a copy of this creature."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = Conditions.CreatureDiedThisTurn
        effect = Effects.CreateTokenCopyOfTarget(target = EffectTarget.Self, tapped = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "9"
        artist = "Izzy"
        flavorText = "\"There's no reason for it to fear man.\"\n—Robert Burke"
        imageUri = "https://cards.scryfall.io/normal/front/8/0/800871ee-7394-4a31-98a7-4b92860208a1.jpg?1783913638"
        ruling("2023-11-10", "If Compy Swarm leaves the battlefield before its triggered ability resolves, the token will still enter the battlefield as a copy of Compy Swarm, using Compy Swarm's copiable values from when it was last on the battlefield.")
        ruling("2023-11-10", "The token copy will have Compy Swarm's ability. It will also be able to create copies of itself.")
        ruling("2023-11-10", "The token copy won't copy counters or damage marked on Compy Swarm, nor will it copy other effects that have changed Compy Swarm's power, toughness, types, color, and so on. Normally, this means the token will simply be a Compy Swarm, but if any copy effects have affected the original Compy Swarm, the token will take those into account.")
    }
}
