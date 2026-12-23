package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AysenBureaucrats = card("Aysen Bureaucrats") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Advisor"
    power = 1
    toughness = 1
    oracleText = "{T}: Tap target creature with power 2 or less."

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter.Creature.powerAtMost(2))
        effect = Effects.Tap(creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "3a"
        artist = "Alan Rabinowitz"
        flavorText = "\"I would say that our Bureaucrats are no better than vipers—but I shouldn't insult the vipers.\"\n—Murat, Death Speaker"
        imageUri = "https://cards.scryfall.io/normal/front/9/1/91170faf-3143-4fa8-88d6-eef72e1f5459.jpg?1783947304"
        ruling("2004-10-04", "This checks the power of the creature on activation and on resolution.")
    }
}
