package com.wingedsheep.mtg.sets.definitions.anb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val GoblinGangLeader = card("Goblin Gang Leader") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Warrior"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, create two 1/1 red Goblin creature tokens."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(1, 1, setOf(Color.RED), setOf("Goblin"), count = 2)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "70"
        artist = "Jakub Kasper"
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c069ebf8-5616-4cff-81d9-cd20b20102ee.jpg?1792238783"
    }
}
