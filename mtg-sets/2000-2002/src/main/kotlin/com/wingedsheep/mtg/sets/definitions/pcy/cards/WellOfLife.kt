package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val WellOfLife = card("Well of Life") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "At the beginning of your end step, if you control no untapped lands, you gain 2 life."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = Conditions.Not(Conditions.YouControl(GameObjectFilter.Land.untapped()))
        effect = Effects.GainLife(2)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "141"
        artist = "Tom Wänerstrand"
        flavorText = "When you have given everything, then you have everything to gain.\n—Well inscription"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bf3f4fc3-3819-470d-92d9-98cb390f89b9.jpg?1783945766"
    }
}
