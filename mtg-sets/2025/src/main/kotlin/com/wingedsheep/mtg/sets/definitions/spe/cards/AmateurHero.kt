package com.wingedsheep.mtg.sets.definitions.spe.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val AmateurHero = card("Amateur Hero") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Hero"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, you gain 2 life."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.GainLife(2)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "1"
        artist = "Anthony Devine"
        flavorText = "\"Spider-Man wouldn't hesitate to save others, and neither will I!\""
        imageUri = "https://cards.scryfall.io/normal/front/3/8/38d3b35d-3ae7-4f41-879f-e05146112b24.jpg?1783905375"
    }
}
