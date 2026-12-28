package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val StepRightUp = card("Step Right Up") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Open two Attractions. (Put the top two cards of your Attraction deck onto the battlefield.)"

    spell {
        effect = Effects.OpenAttraction() then Effects.OpenAttraction()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "94"
        artist = "Bruce Brenneise"
        flavorText = "\"Ah, the midway, beating heart of the—well, maybe the big top is the heart. If there were two hearts, then the midway—or the lungs. Lungs or stomach!\"\n—Captain Rex Nebula"
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7ea143b9-140a-4e73-9c23-79327df1ccfa.jpg?1783920574"
    }
}
