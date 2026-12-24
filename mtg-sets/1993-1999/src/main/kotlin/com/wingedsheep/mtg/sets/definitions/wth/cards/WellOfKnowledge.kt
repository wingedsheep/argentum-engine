package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction

val WellOfKnowledge = card("Well of Knowledge") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}: Draw a card. Any player may activate this ability but only during their draw step."

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.DrawCards(1)
        restrictions = listOf(
            ActivationRestriction.AnyPlayerMay,
            ActivationRestriction.OnlyDuringYourTurn,
            ActivationRestriction.DuringStep(Step.DRAW)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "162"
        artist = "D. Alexander Gregory"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/5184b967-f474-4c9b-9a20-65ddb0d6e4f8.jpg?1783946710"
        ruling("2004-10-04", "Each player may use this ability as many times as they choose during their turn’s draw step.")
    }
}
