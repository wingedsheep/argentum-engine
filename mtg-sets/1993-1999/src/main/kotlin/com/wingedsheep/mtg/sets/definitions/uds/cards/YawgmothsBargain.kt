package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SkipStepOrPhase

val YawgmothsBargain = card("Yawgmoth's Bargain") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Skip your draw step.\n" +
        "Pay 1 life: Draw a card."

    staticAbility {
        ability = SkipStepOrPhase(TurnPart.DRAW_STEP)
    }

    activatedAbility {
        cost = Costs.PayLife(1)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "75"
        artist = "Michael Sutfin"
        flavorText = "He craves only one commodity."
        imageUri = "https://cards.scryfall.io/normal/front/8/6/86901bf2-7722-43f8-b879-7a30630371fa.jpg?1783946070"
    }
}
