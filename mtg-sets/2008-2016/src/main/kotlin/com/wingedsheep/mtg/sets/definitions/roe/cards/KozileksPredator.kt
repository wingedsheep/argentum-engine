package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Kozilek's Predator
 * {3}{G}
 * Creature — Eldrazi Drone
 * 3/3
 * When this creature enters, create two 0/1 colorless Eldrazi Spawn creature tokens. They have
 * "Sacrifice this token: Add {C}."
 */
val KozileksPredator = card("Kozilek's Predator") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Eldrazi Drone"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, create two 0/1 colorless Eldrazi Spawn creature tokens. " +
        "They have \"Sacrifice this token: Add {C}.\""

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateEldraziSpawn(2)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "193"
        artist = "Steve Argyle"
        flavorText = "It's difficult to outwit something that doesn't speak, strategize, or even think."
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4ab37d0e-5542-4ae0-a48e-d0a4e6bf48e7.jpg?1783941963"
    }
}
