package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val MandroidSquadron = card("Mandroid Squadron") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Artifact Creature — Human Soldier"
    power = 0
    toughness = 4
    oracleText = "When this creature enters, you gain 2 life."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.GainLife(2)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "841"
        artist = "Carlos Dattoli"
        flavorText = "The Avengers have extraordinary powers and abilities. Mandroid armor lets S.H.I.E.L.D. even the score."
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e8f79cb4-81f1-465a-a71b-d69a0185a304.jpg?1783902996"
    }
}
