package com.wingedsheep.mtg.sets.definitions.ktk.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Avalanche Tusker
 * {2}{G}{U}{R}
 * Creature — Elephant Warrior
 * 6/4
 * Whenever Avalanche Tusker attacks, target creature defending player controls blocks it this combat if able.
 */
val AvalancheTusker = card("Avalanche Tusker") {
    manaCost = "{2}{G}{U}{R}"
    colorIdentity = "URG"
    typeLine = "Creature — Elephant Warrior"
    power = 6
    toughness = 4
    oracleText = "Whenever Avalanche Tusker attacks, target creature defending player controls blocks it this combat if able."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val creature = target(TargetFilter.Creature.defendingPlayerControls())
        effect = Effects.ForceBlock(creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "166"
        artist = "Matt Stewart"
        flavorText = "\"Hold the high ground, then bring it to your enemy.\" —Surrak, khan of the Temur"
        imageUri = "https://cards.scryfall.io/normal/front/4/0/408e3f12-53d5-45f4-8ccc-6c00f8a9c6fe.jpg?1562785458"
    }
}
