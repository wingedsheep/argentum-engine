package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Convalescence = card("Convalescence") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, if you have 10 or less life, you gain 1 life."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.LifeAtMost(10)
        effect = Effects.GainLife(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "5"
        artist = "D. Alexander Gregory"
        flavorText = "Selenia had hurt Mirri terribly, but injuries of the flesh could be treated. The wounds she had torn in Crovax's soul would never close."
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0fd49a61-42ba-400a-8ca9-9f6058bf85ca.jpg?1783946532"
        ruling("2004-10-04", "The life total is checked when it triggers and the ability will be put on the stack only if you have 10 life or less. It checks again on resolution and does nothing if you have more life by then.")
    }
}
