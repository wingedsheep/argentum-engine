package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Drifting Shade
 * {3}{B}
 * Creature — Shade
 * 1 / 1
 *
 * Flying
 * {B}: This creature gets +1/+1 until end of turn.
 */
val DriftingShade = card("Drifting Shade") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Shade"
    oracleText = "Flying\n{B}: This creature gets +1/+1 until end of turn."
    power = 1
    toughness = 1

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{B}")
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
        description = "{B}: This creature gets +1/+1 until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "96"
        artist = "Tomasz Jedruszek"
        flavorText = "It stalks the fens by the light of the full moon, gathering shadows as it floats among them."
        imageUri = "https://cards.scryfall.io/normal/front/0/0/00dcb25e-764b-47d6-bec4-225aaace77b0.jpg"
    }
}
