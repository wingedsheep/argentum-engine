package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

/**
 * Lightning Serpent
 * {X}{R}
 * Creature — Elemental Serpent
 * 2/1
 *
 * Trample, haste
 * This creature enters with X +1/+0 counters on it.
 * At the beginning of the end step, sacrifice this creature.
 */
val LightningSerpent = card("Lightning Serpent") {
    manaCost = "{X}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental Serpent"
    oracleText = "Trample, haste\n" +
        "This creature enters with X +1/+0 counters on it.\n" +
        "At the beginning of the end step, sacrifice this creature."
    power = 2
    toughness = 1

    keywords(Keyword.TRAMPLE, Keyword.HASTE)

    replacementEffect(
        EntersWithDynamicCounters(
            counterType = CounterType.PLUS_ONE_PLUS_ZERO,
            count = DynamicAmounts.xValue()
        )
    )

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        effect = SacrificeSelfEffect
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "88"
        artist = "John Avon"
        flavorText = "Ice exploded into steam in its wake, hissing like a thousand serpents hailing their blazing master."
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f6b4f4b6-51cd-4ae0-9585-82ad964853ba.jpg"
    }
}
