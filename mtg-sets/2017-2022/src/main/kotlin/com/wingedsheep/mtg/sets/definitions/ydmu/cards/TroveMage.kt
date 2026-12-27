package com.wingedsheep.mtg.sets.definitions.ydmu.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val TroveMage = card("Trove Mage") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, seek an artifact card from among the top ten cards of your library, then shuffle."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Library.seek(GameObjectFilter.Artifact, top = 10) then Effects.ShuffleLibrary()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "6"
        artist = "Nino Vecia"
        imageUri = "https://cards.scryfall.io/normal/front/2/2/22d169cf-08b4-40eb-aee3-14d0496c38fd.jpg?1783921002"
    }
}
