package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedExceptBy
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Dread Warlock
 * {1}{B}{B}
 * Creature — Human Wizard Warlock
 * 2/2
 * This creature can't be blocked except by black creatures.
 */
val DreadWarlock = card("Dread Warlock") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Wizard Warlock"
    power = 2
    toughness = 2
    oracleText = "This creature can't be blocked except by black creatures."

    staticAbility {
        ability = CantBeBlockedExceptBy(blockerFilter = GameObjectFilter.Creature.withColor(Color.BLACK))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "94"
        artist = "Daarken"
        flavorText = "\"I don't know who to pity more: those who flee from my presence or the damned who can withstand it.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4f964660-c2db-4995-bb16-65383362cf19.jpg"
    }
}
