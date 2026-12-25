package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CreateAdditionalToken

val TippyToeTerrificPartner = card("Tippy-Toe, Terrific Partner") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Squirrel Hero"
    power = 2
    toughness = 4
    oracleText = "If you would create one or more tokens, instead create those tokens plus an additional Food " +
        "token. (It's an artifact with \"{2}, {T}, Sacrifice this token: You gain 3 life.\")\n" +
        "At the beginning of your end step, if you gained life this turn, draw a card."

    replacementEffect(CreateAdditionalToken(additionalTokenType = "Food"))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = Conditions.YouGainedLifeThisTurn
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "734"
        artist = "Allen Douglas"
        flavorText = "Squirrel Girl's bravest and bestest friend."
        imageUri = "https://cards.scryfall.io/normal/front/6/0/6082ab9f-290e-4230-84a0-46c7f8ed712d.jpg?1783903035"
    }
}
