package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Serendib Sorcerer — Planar Chaos #61
 * {1}{U}{U} · Creature — Human Wizard Sorcerer · 1/1
 *
 * {T}: Target creature other than this creature has base power and toughness 0/2 until end of turn.
 *
 * The blue color-shifted Sorceress Queen.
 */
val SerendibSorcerer = card("Serendib Sorcerer") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard Sorcerer"
    power = 1
    toughness = 1
    oracleText = "{T}: Target creature other than this creature has base power and toughness 0/2 until end of turn."

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter.OtherCreature)
        effect = Effects.SetBasePowerAndToughness(0, 2, creature, Duration.EndOfTurn)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "61"
        artist = "Dan Murayama Scott"
        flavorText = "\"Even a dragon is humble as a kitten if it thinks itself a slave.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0bbfd6aa-2fc9-4628-aa17-3ff0c30dc804.jpg?1783943158"
    }
}
