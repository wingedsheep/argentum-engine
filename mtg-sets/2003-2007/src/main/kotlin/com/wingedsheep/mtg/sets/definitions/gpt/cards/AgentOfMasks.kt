package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val AgentOfMasks = card("Agent of Masks") {
    manaCost = "{3}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Creature — Human Advisor"
    power = 2
    toughness = 3
    oracleText = "At the beginning of your upkeep, each opponent loses 1 life. You gain life equal to the life lost this way."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.DrainLife(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "100"
        artist = "Matt Thompson"
        flavorText = "\"You say that I am two-faced? Enough with the flattery. We have business to conduct.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7e9b0ab4-5c6b-494d-926d-daa38a3ac640.jpg"
    }
}
