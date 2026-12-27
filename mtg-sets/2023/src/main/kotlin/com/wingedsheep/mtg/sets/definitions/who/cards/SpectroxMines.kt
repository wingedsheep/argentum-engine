package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SpectroxMines = card("Spectrox Mines") {
    colorIdentity = ""
    typeLine = "Plane — Androzani Minor"
    oracleText = "When you planeswalk to Spectrox Mines and at the beginning of your upkeep, you lose 3 life and create a Treasure token.\nWhenever chaos ensues, create a Food token and a 2/2 black Human Rogue creature token."

    triggeredAbility {
        trigger = Triggers.or(VariantTriggers.planeswalkTo(), Triggers.you.beginningOf(Step.UPKEEP))
        effect = Effects.LoseLife(3, EffectTarget.Controller) then Effects.CreateTreasure()
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.CreateTokensTogether(
            Effects.CreateFood(),
            Effects.CreateToken(2, 2, setOf(Color.BLACK), setOf("Human", "Rogue")),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "599"
        artist = "Álvaro Calvo Escudero"
        imageUri = "https://cards.scryfall.io/normal/front/8/4/84933e48-8b10-4ccf-a7e8-140fbb9c0c9b.jpg?1783914451"
    }
}
