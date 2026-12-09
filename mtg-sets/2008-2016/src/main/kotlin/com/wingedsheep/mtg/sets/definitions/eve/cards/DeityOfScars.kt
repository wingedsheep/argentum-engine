package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Deity of Scars
 * {B/G}{B/G}{B/G}{B/G}{B/G}
 * Creature — Spirit Avatar
 * 7/7
 * Trample
 * This creature enters with two -1/-1 counters on it.
 * {B/G}, Remove a -1/-1 counter from this creature: Regenerate this creature.
 */
val DeityOfScars = card("Deity of Scars") {
    manaCost = "{B/G}{B/G}{B/G}{B/G}{B/G}"
    colorIdentity = "BG"
    typeLine = "Creature — Spirit Avatar"
    power = 7
    toughness = 7
    oracleText = "Trample\n" +
        "This creature enters with two -1/-1 counters on it.\n" +
        "{B/G}, Remove a -1/-1 counter from this creature: Regenerate this creature."

    keywords(Keyword.TRAMPLE)

    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.MINUS_ONE_MINUS_ONE,
            count = 2,
            selfOnly = true
        )
    )

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B/G}"), Costs.RemoveCounterFromSelf(CounterType.MINUS_ONE_MINUS_ONE))
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "118"
        artist = "Steve Prescott"
        flavorText = "\"His skin cuts swords.\"\n—*The Seer's Parables*"
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7efc2cc8-2445-4d64-b1c5-26483efbcc30.jpg"
    }
}
