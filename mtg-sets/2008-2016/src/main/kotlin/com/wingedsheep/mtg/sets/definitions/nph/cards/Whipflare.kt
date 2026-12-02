package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Whipflare
 * {1}{R}
 * Sorcery
 * Whipflare deals 2 damage to each nonartifact creature.
 */
val Whipflare = card("Whipflare") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Whipflare deals 2 damage to each nonartifact creature."

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.nonartifact()),
            Effects.DealDamage(2, EffectTarget.IterationEntity),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "102"
        artist = "Johann Bodin"
        flavorText = "The slag-workers wasted no time in creating their own flare pulses to cleanse the area of the *incompleat*."
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5a7e6c10-d066-4967-932f-5b6c8d74568b.jpg?1783941303"
    }
}
