package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Dominate = card("Dominate") {
    manaCost = "{X}{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Gain control of target creature with mana value X or less."

    spell {
        val t = target(TargetFilter.Creature.manaValueAtMostX())
        effect = Effects.GainControl(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "31"
        artist = "Scott Hampton"
        flavorText = "\"I've come to reclaim what is mine. And you, Greven, are mine.\"\n—Volrath"
        imageUri = "https://cards.scryfall.io/normal/front/6/3/63b2dcb1-8c3e-434c-865a-196d4d799706.jpg?1783945837"
    }
}
