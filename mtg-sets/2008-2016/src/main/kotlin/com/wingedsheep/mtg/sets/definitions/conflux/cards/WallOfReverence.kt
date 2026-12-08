package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Wall of Reverence
 * {3}{W}
 * Creature — Spirit Wall
 * 1/6
 * Defender, flying
 * At the beginning of your end step, you may gain life equal to the power of target creature you control.
 *
 * The trigger targets on going on the stack (Conjurer's Closet's shape); the "you may" wraps the
 * gain in [Effects.May], and [DynamicAmounts.powerOf] reads the target's projected power at
 * resolution (Swords to Plowshares' read).
 */
val WallOfReverence = card("Wall of Reverence") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spirit Wall"
    power = 1
    toughness = 6
    oracleText = "Defender, flying\n" +
        "At the beginning of your end step, you may gain life equal to the power of target creature you control."

    keywords(Keyword.DEFENDER, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.May(Effects.GainLife(DynamicAmounts.powerOf(creature)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Wayne Reynolds"
        flavorText = "The lives of elves are long, but their memories are longer. Even after death, they do not desert their homes."
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2fa3fc82-fc5a-4f60-bcd6-363c2deb769d.jpg?1783942490"
    }
}
