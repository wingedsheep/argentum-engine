package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Comet Storm — Worldwake #76 (canonical printing)
 * {X}{R}{R} · Instant
 *
 * Multikicker {1} (You may pay an additional {1} any number of times as you cast this spell.)
 * Choose any target, then choose another target for each time this spell was kicked. Comet Storm
 * deals X damage to each of them.
 *
 * The kick count is announced with X, before targets (CR 601.2b, then 601.2c), so the target count
 * is exactly 1 + `castChoice(KICKED)`: each multikicker cast variant is offered and validated at
 * its own count, read off the cast's declaration while the card is still in hand. The targets are
 * one requirement, so they are all different; each still-legal one takes X damage.
 */
val CometStorm = card("Comet Storm") {
    manaCost = "{X}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Multikicker {1} (You may pay an additional {1} any number of times as you cast this spell.)\n" +
        "Choose any target, then choose another target for each time this spell was kicked. " +
        "Comet Storm deals X damage to each of them."

    keywordAbility(KeywordAbility.multikicker("{1}"))

    spell {
        target(
            Targets.AnyExactly(
                DynamicAmounts.castChoice(ChoiceSlot.KICKED) + 1,
                description = "any target, plus another target for each time this spell was kicked",
            )
        )
        effect = Effects.ForEachTarget(
            Effects.DealDamage(DynamicAmounts.xValue(), EffectTarget.ContextTarget(0))
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "76"
        artist = "Jung Park"
        imageUri = "https://cards.scryfall.io/normal/front/5/8/58d8b2c8-7afe-4299-b59b-8cd2cdc8d4cb.jpg?1783942051"
        ruling(
            "2010-03-01",
            "The number of targets you choose for Comet Storm is one more than the number of times it's kicked. " +
                "First you declare how many times you're going to kick the spell (at the same time you declare the " +
                "value of X), then you choose the targets accordingly, then you pay the costs."
        )
        ruling("2010-03-01", "Each target you choose must be different.")
        ruling(
            "2010-03-01",
            "As long as any of its targets are legal at the time Comet Storm resolves, Comet Storm will deal X " +
                "damage to each of those legal targets."
        )
    }
}
