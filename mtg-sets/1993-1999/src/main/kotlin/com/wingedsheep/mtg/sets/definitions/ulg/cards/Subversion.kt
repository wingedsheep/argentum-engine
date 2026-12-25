package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Subversion = card("Subversion") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, each opponent loses 1 life. You gain life equal to the life lost " +
        "this way."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.DrainLife(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "68"
        artist = "Rob Alexander"
        flavorText = "Kerrick's corrupt domain swelled like a blister on Tolaria's skin."
        imageUri = "https://cards.scryfall.io/normal/front/5/0/50f1bca9-5831-4e8b-8920-f28ebb3ffb27.jpg?1783946238"
        ruling("2004-10-04", "This is loss of life, not damage. It can’t be prevented.")
    }
}
