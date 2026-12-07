package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Breath of Malfegor
 * {3}{B}{R}
 * Instant
 * Breath of Malfegor deals 5 damage to each opponent.
 */
val BreathOfMalfegor = card("Breath of Malfegor") {
    manaCost = "{3}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Instant"
    oracleText = "Breath of Malfegor deals 5 damage to each opponent."

    spell {
        effect = Effects.DealDamage(5, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "35"
        artist = "Vance Kovacs"
        flavorText = "The blood of the demons quickened as their master rose over the battlefield. " +
            "The blood of the angels also quickened: here was the chance to finally end the war " +
            "started millennia ago."
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a12e4d0-8471-46ac-85e4-a2ea5be8bf8f.jpg"
    }
}
