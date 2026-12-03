package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Moriok Replica
 * {3}
 * Artifact Creature — Warrior
 * 2/2
 * {1}{B}, Sacrifice this creature: You draw two cards and you lose 2 life.
 */
val MoriokReplica = card("Moriok Replica") {
    manaCost = "{3}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Warrior"
    power = 2
    toughness = 2
    oracleText = "{1}{B}, Sacrifice this creature: You draw two cards and you lose 2 life."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}"), Costs.SacrificeSelf)
        effect = Effects.DrawCards(2) then Effects.LoseLife(2, EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "178"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "All the secrets of the Moriok with only a trace of their corruption."
        imageUri = "https://cards.scryfall.io/normal/front/4/8/480311ae-b9af-4fb7-881b-35566598cf07.jpg?1783941703"
    }
}
