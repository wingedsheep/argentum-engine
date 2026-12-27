package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SakuraTribeScout = card("Sakura-Tribe Scout") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Snake Shaman Scout"
    power = 1
    toughness = 1
    oracleText = "{T}: You may put a land card from your hand onto the battlefield."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.May(Patterns.Hand.putFromHand(filter = GameObjectFilter.Land))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "144"
        artist = "Darrell Riche"
        flavorText = "\"Scouts of the Sakura Tribe spent two years wandering the forest to learn every leaf and tree. That knowledge was called upon during the Kami War to ensure the orochi's survival.\"\n—*The History of Kamigawa*"
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9cbdda50-8a27-4094-849d-b6f66def82ce.jpg?1783944134"
    }
}
