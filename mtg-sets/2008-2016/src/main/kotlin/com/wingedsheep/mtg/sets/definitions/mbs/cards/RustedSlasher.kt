package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Rusted Slasher
 * {4}
 * Artifact Creature — Phyrexian Horror
 * 4/1
 * Sacrifice an artifact: Regenerate this creature.
 */
val RustedSlasher = card("Rusted Slasher") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Phyrexian Horror"
    power = 4
    toughness = 1
    oracleText = "Sacrifice an artifact: Regenerate this creature."

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Artifact)
        effect = Effects.Regenerate(EffectTarget.Self)
        description = "Sacrifice an artifact: Regenerate this creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "128"
        artist = "Adrian Smith"
        flavorText = "\"It's a beautiful vision. Discarded debris is reborn as a singular entity.\"\n—Urabrask the Hidden"
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f2228ee5-507a-46ba-82ae-72ba3088a568.jpg"
    }
}
