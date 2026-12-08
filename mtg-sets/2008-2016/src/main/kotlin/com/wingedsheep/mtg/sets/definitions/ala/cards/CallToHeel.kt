package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Call to Heel
 * {1}{U}
 * Instant
 * Return target creature to its owner's hand. Its controller draws a card.
 *
 * "Its controller" is the creature's controller as it last existed on the battlefield,
 * resolved through last-known information after the bounce (same shape as Vapor Snag).
 */
val CallToHeel = card("Call to Heel") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Return target creature to its owner's hand. Its controller draws a card."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.ReturnToHand(creature) then Effects.DrawCards(1, EffectTarget.TargetController)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "32"
        artist = "Randy Gallegos"
        flavorText = "On Bant, a sigil is both a prize of honor and a bond of duty. " +
            "The one who bears it may be called to fulfill that charge at any moment."
        imageUri = "https://cards.scryfall.io/normal/front/0/2/0206c951-e38f-43ae-b4d2-0c71b6ccf8b1.jpg?1783942577"
    }
}
