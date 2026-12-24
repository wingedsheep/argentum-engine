package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FatalBlow = card("Fatal Blow") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Destroy target creature that was dealt damage this turn. It can't be regenerated."

    spell {
        val creature = target(TargetFilter.Creature.wasDealtDamageThisTurn())
        effect = Effects.Destroy(creature, noRegenerate = true)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "67"
        artist = "George Pratt"
        flavorText = "\"What is crueler? To let a wound of the heart fester, or to simply cut it out?\"\n—Crovax"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/044dc7c2-6198-4526-b79a-f3d8ee7a157a.jpg?1783946734"
        ruling("2008-04-01", "Fatal Blow can’t target a creature that hasn’t been dealt damage this turn.")
        ruling("2008-04-01", "Fatal Blow cares whether the creature had been dealt damage during the turn, not whether there is still damage on it. If the creature had regenerated, causing all damage to clear, Fatal Blow can still target and destroy it.")
    }
}
