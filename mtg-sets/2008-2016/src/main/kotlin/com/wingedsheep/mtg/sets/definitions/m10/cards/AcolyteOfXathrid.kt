package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Acolyte of Xathrid
 * {B}
 * Creature — Human Cleric
 * 0/1
 * {1}{B}, {T}: Target player loses 1 life.
 */
val AcolyteOfXathrid = card("Acolyte of Xathrid") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Cleric"
    power = 0
    toughness = 1
    oracleText = "{1}{B}, {T}: Target player loses 1 life."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}"), Costs.Tap)
        val t = target(Targets.Player)
        effect = Effects.LoseLife(1, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "83"
        artist = "Chris Rahn"
        flavorText = "Like all priests, she gives her blessings only to those truly worthy of them."
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4b0b14d4-41de-42ac-9894-77bbcebaabfc.jpg"
    }
}
