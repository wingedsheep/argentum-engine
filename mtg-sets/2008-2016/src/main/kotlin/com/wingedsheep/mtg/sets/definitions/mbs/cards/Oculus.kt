package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Oculus
 * {1}{U}
 * Creature — Phyrexian Homunculus
 * 1/1
 * When this creature dies, you may draw a card.
 */
val Oculus = card("Oculus") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Phyrexian Homunculus"
    power = 1
    toughness = 1
    oracleText = "When this creature dies, you may draw a card."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.May(Effects.DrawCards(1))
        description = "When this creature dies, you may draw a card."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "29"
        artist = "Dan Murayama Scott"
        flavorText = "\"In its gaze I saw no mercy, no recognition that I was worthy to exist.\"\n—Kara Vrist, Neurok agent"
        imageUri = "https://cards.scryfall.io/normal/front/6/7/673bebb4-9c82-40ca-8552-b9030e961005.jpg"
    }
}
