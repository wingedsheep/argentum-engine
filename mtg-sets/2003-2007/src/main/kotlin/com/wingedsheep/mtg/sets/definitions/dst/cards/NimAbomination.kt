package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NimAbomination = card("Nim Abomination") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    power = 3
    toughness = 4
    oracleText = "At the beginning of your end step, if this creature is untapped, you lose 3 life."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = Conditions.SourceIsUntapped
        effect = Effects.LoseLife(3, EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "49"
        artist = "Jim Murray"
        flavorText = "It is one of the oldest nim, steeped so long in the Dross that it has lost all vestiges of humanity."
        imageUri = "https://cards.scryfall.io/normal/front/1/0/1072fef6-3a58-41bb-8d34-0aaedf827aa5.jpg?1783944442"
    }
}
