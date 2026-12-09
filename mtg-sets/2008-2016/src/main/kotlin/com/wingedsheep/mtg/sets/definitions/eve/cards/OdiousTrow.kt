package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Odious Trow
 * {B/G}
 * Creature — Troll
 * 1/1
 * {1}{B/G}: Regenerate this creature.
 */
val OdiousTrow = card("Odious Trow") {
    manaCost = "{B/G}"
    colorIdentity = "BG"
    typeLine = "Creature — Troll"
    power = 1
    toughness = 1
    oracleText = "{1}{B/G}: Regenerate this creature."

    activatedAbility {
        cost = Costs.Mana("{1}{B/G}")
        effect = Effects.Regenerate(EffectTarget.Self)
        description = "{1}{B/G}: Regenerate this creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "125"
        artist = "Warren Mahy"
        flavorText = "Trows are the vile trolls that lurk in the bogs of Shadowmoor. They reappear each night to frighten the living and gnaw the dead."
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bc2e0c36-645a-46c8-bd9e-4b8b591dfb58.jpg"
    }
}
