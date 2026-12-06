package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Strength of the Tajuru — Worldwake #113 (canonical printing)
 * {X}{G}{G} · Instant
 *
 * Multikicker {1} (You may pay an additional {1} any number of times as you cast this spell.)
 * Choose target creature, then choose another target creature for each time this spell was
 * kicked. Put X +1/+1 counters on each of them.
 *
 * Comet Storm's shape over creatures: the kick count is announced with X, before targets, so the
 * spell takes exactly 1 + `castChoice(KICKED)` distinct target creatures; each still-legal one
 * gets X +1/+1 counters.
 */
val StrengthOfTheTajuru = card("Strength of the Tajuru") {
    manaCost = "{X}{G}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Multikicker {1} (You may pay an additional {1} any number of times as you cast this spell.)\n" +
        "Choose target creature, then choose another target creature for each time this spell was kicked. " +
        "Put X +1/+1 counters on each of them."

    keywordAbility(KeywordAbility.multikicker("{1}"))

    spell {
        targets(TargetFilter.Creature, exactly = DynamicAmounts.castChoice(ChoiceSlot.KICKED) + 1)
        effect = Effects.ForEachTarget(
            Effects.AddDynamicCounters(
                CounterType.PLUS_ONE_PLUS_ONE,
                DynamicAmounts.xValue(),
                EffectTarget.ContextTarget(0),
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "113"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6a06885-08e9-4f5a-8752-fa0945ad7701.jpg?1783942043"
        ruling(
            "2010-03-01",
            "The number of targets you choose for Strength of the Tajuru is one more than the number of times " +
                "it's kicked. First you declare how many times you're going to kick the spell (at the same time " +
                "you declare the value of X), then you choose the targets accordingly, then you pay the costs. No " +
                "player can respond between the time you declare how many times you'll kick the spell and the time " +
                "you choose the targets."
        )
        ruling(
            "2010-03-01",
            "As long as any of its targets are legal at the time Strength of the Tajuru resolves, you'll put X " +
                "+1/+1 counters on each of those legal targets."
        )
        ruling("2010-03-01", "Each target you choose must be different.")
        ruling(
            "2010-03-01",
            "For example, if you want to put four +1/+1 counters on each of three different targets, that means " +
                "X is 4 and you're kicking the spell twice. You'll pay a mana cost of {4}{G}{G}, plus a kicker cost " +
                "of {1}, plus another kicker cost of {1}, for a total of {6}{G}{G}."
        )
    }
}
