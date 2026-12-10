package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Kinscaer Harpoonist
 * {3}{U}
 * Creature — Kithkin Soldier
 * 2/2
 * Flying
 * Whenever this creature attacks, you may have target creature lose flying until end of turn.
 */
val KinscaerHarpoonist = card("Kinscaer Harpoonist") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Kithkin Soldier"
    power = 2
    toughness = 2
    oracleText = "Flying\nWhenever this creature attacks, you may have target creature lose flying until end of turn."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val creature = target(TargetFilter.Creature)
        optional = true
        effect = Effects.RemoveKeyword(Keyword.FLYING, creature, Duration.EndOfTurn)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "41"
        artist = "Thomas M. Baxa"
        flavorText = "The suspicious kithkin of Kinscaer patrol the skies, their eyes attuned to the shapes of outsiders."
        imageUri = "https://cards.scryfall.io/normal/front/1/3/13cfde34-f76b-47ab-b83e-1c188d61a613.jpg"
    }
}
