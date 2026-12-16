package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Coral Trickster
 * {1}{U}
 * Creature — Merfolk Rogue
 * 2/1
 * Morph {U}
 * When this creature is turned face up, you may tap or untap target permanent.
 */
val CoralTrickster = card("Coral Trickster") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Rogue"
    power = 2
    toughness = 1
    oracleText = "Morph {U} (You may cast this card face down as a 2/2 creature for {3}. Turn it face up any time for its morph cost.)\n" +
        "When this creature is turned face up, you may tap or untap target permanent."

    triggeredAbility {
        trigger = Triggers.self.turnedFaceUp()
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.May(
            Effects.Modal(
                modes = listOf(
                    Mode.noTarget(Effects.Tap(permanent), "Tap that permanent"),
                    Mode.noTarget(Effects.Untap(permanent), "Untap that permanent")
                ),
                chooseCount = 1,
                countsAsModalSpell = false
            )
        )
        description = "When this creature is turned face up, you may tap or untap target permanent."
    }

    morph = "{U}"

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "54"
        artist = "D. Alexander Gregory"
        flavorText = "They wait in darkened depths, laughing eagerly."
        imageUri = "https://cards.scryfall.io/normal/front/f/f/ffcdcfa1-f499-4d95-9d79-3b3996cd75ed.jpg"
    }
}
