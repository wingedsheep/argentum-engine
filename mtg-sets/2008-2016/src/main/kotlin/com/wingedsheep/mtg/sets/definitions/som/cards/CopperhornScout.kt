package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Copperhorn Scout
 * {G}
 * Creature — Elf Scout
 * 1/1
 *
 * Whenever this creature attacks, untap each other creature you control.
 */
val CopperhornScout = card("Copperhorn Scout") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Scout"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature attacks, untap each other creature you control."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ForEachInGroup(
            GroupFilter.OtherCreaturesYouControl,
            Effects.Untap(EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "116"
        artist = "Shelly Wan"
        flavorText = "Fangren spur may sound louder, but Viridian resurgents claim that the horn of the vorrac creates a truer, more inspiring note."
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4ee7f99e-7324-4d16-b163-8f1b2edb7b89.jpg?1783941719"
    }
}
