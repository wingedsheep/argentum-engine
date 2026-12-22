package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val JabarisInfluence = card("Jabari's Influence") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Cast this spell only after combat.\n" +
        "Gain control of target nonartifact, nonblack creature that attacked you this turn and put a -1/-0 " +
        "counter on it."

    spell {
        castOnlyIf(Conditions.AfterCombat)
        val attacker = target(TargetFilter.Creature.nonartifact().notColor(Color.BLACK).attackedYouThisTurn())
        effect = Effects.GainControl(attacker) then Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ZERO, 1, attacker)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Gerry Grace"
        flavorText = "\"Common soldiers can't understand what a sidar knows: the enemy can be a resource.\"\n—Sidar Jabari"
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c9f764d7-4c18-40ef-8373-ef1e2a88007e.jpg?1783947120"
    }
}
