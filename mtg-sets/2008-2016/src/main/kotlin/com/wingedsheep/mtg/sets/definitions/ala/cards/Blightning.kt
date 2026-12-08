package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Blightning
 * {1}{B}{R}
 * Sorcery
 * Blightning deals 3 damage to target player or planeswalker. That player or that planeswalker's
 * controller discards two cards.
 */
val Blightning = card("Blightning") {
    manaCost = "{1}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Sorcery"
    oracleText = "Blightning deals 3 damage to target player or planeswalker. " +
        "That player or that planeswalker's controller discards two cards."

    spell {
        val t = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(3, t) then
            Effects.If(
                condition = Conditions.TargetIsPlayer(0),
                then = Effects.Discard(2, t),
                otherwise = Effects.Discard(2, EffectTarget.TargetController)
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "156"
        artist = "Thomas M. Baxa"
        flavorText = "While the smell of burning flesh is common in Grixis, the odor of smoldering brain matter is a rare treat."
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3c05e8a2-b7d0-4f24-b2ae-8e4db30e5842.jpg?1783942548"
        ruling("2008-10-01", "The targeted player will discard two cards even if some or all of Blightning's damage is prevented or redirected.")
    }
}
