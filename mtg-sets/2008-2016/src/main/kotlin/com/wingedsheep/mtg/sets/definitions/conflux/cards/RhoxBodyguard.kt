package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Rhox Bodyguard
 * {3}{G}{W}
 * Creature — Rhino Monk Soldier
 * 2/3
 * Exalted
 * When this creature enters, you gain 3 life.
 */
val RhoxBodyguard = card("Rhox Bodyguard") {
    manaCost = "{3}{G}{W}"
    typeLine = "Creature — Rhino Monk Soldier"
    power = 2
    toughness = 3
    oracleText = "Exalted (Whenever a creature you control attacks alone, that creature gets +1/+1 " +
        "until end of turn.)\nWhen this creature enters, you gain 3 life."

    keywords(Keyword.EXALTED)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.GainLife(3)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "122"
        artist = "Sal Villagran"
        flavorText = "An enlightened soul caged in a body made for battle."
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1e9f43c8-9df6-49df-b145-4a19bc55e8f4.jpg?1783942465"
    }
}
