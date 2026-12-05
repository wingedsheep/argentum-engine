package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Dread Drone
 * {4}{B}
 * Creature — Eldrazi Drone
 * 4/1
 * When this creature enters, create two 0/1 colorless Eldrazi Spawn creature tokens. They have
 * "Sacrifice this token: Add {C}."
 */
val DreadDrone = card("Dread Drone") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Eldrazi Drone"
    power = 4
    toughness = 1
    oracleText = "When this creature enters, create two 0/1 colorless Eldrazi Spawn creature tokens. " +
        "They have \"Sacrifice this token: Add {C}.\""

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateEldraziSpawn(2)
        description = "When this creature enters, create two 0/1 colorless Eldrazi Spawn creature tokens. " +
            "They have \"Sacrifice this token: Add {C}.\""
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "108"
        artist = "Raymond Swanland"
        flavorText = "Each Eldrazi ancient spawned a lineage of horrors in unfathomable shapes."
        imageUri = "https://cards.scryfall.io/normal/front/3/8/38d65339-e419-40b9-814a-374874f5585f.jpg?1783941986"
    }
}
