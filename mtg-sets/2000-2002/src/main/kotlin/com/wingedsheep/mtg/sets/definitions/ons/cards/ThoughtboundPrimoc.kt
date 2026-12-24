package com.wingedsheep.mtg.sets.definitions.ons.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.core.Step

/**
 * Thoughtbound Primoc
 * {2}{R}
 * Creature — Bird Beast
 * 2/3
 * Flying
 * At the beginning of your upkeep, if a player controls more Wizards
 * than each other player, that player gains control of Thoughtbound Primoc.
 */
val ThoughtboundPrimoc = card("Thoughtbound Primoc") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Bird Beast"
    power = 2
    toughness = 3
    oracleText = "Flying\nAt the beginning of your upkeep, if a player controls more Wizards than each other player, that player gains control of Thoughtbound Primoc."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.APlayerControlsMostOfSubtype(Subtype("Wizard"))
        effect = Effects.GainControlByMostOfSubtype(Subtype("Wizard"))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "240"
        artist = "Jeff Miracola"
        flavorText = "It has learned to anticipate its master's wishes."
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e89156b5-8bdb-41d1-a7aa-63f770a9b070.jpg?1562950377"
    }
}
