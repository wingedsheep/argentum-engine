package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val WakandanShieldGuard = card("Wakandan Shield Guard") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 1
    toughness = 1
    oracleText = "When this creature enters, create a 1/1 white Soldier creature token."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Soldier"),
            colors = setOf(Color.WHITE),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "613"
        artist = "Taurin Clarke"
        flavorText = "\"Hail Wakanda! Hail Damisa-Sarki!\""
        imageUri = "https://cards.scryfall.io/normal/front/4/7/47eba4f9-8276-4367-8ff5-53a066e8c729.jpg?1783903077"
    }
}
