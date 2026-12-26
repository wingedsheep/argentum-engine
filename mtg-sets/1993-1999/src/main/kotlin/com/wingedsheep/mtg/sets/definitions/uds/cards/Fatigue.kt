package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Fatigue = card("Fatigue") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Target player skips their next draw step."

    spell {
        val t = target(Targets.Player)
        effect = Effects.SkipNextStepOrPhase(TurnPart.DRAW_STEP, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "32"
        artist = "Jeff Miracola"
        flavorText = "\"Mind if I just lie down right here for a few weeks?\""
        imageUri = "https://cards.scryfall.io/normal/front/6/6/660fb109-dd65-4410-99b9-a2a14f8ea202.jpg?1783946080"
    }
}
