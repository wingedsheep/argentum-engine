package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Belligerent Hatchling
 * {3}{R/W}
 * Creature — Elemental
 * 6/6
 *
 * First strike
 * This creature enters with four -1/-1 counters on it.
 * Whenever you cast a red spell, remove a -1/-1 counter from this creature.
 * Whenever you cast a white spell, remove a -1/-1 counter from this creature.
 *
 * The Hatchling cycle's shape: an [EntersWithCounters] self-replacement for the four counters, then
 * one `Triggers.you.casts(GameObjectFilter.Any.withColor(...))` trigger per hybrid colour, each
 * removing one -1/-1 counter from `EffectTarget.Self`. A spell that is both colours triggers both
 * abilities (two counters come off), and a trigger resolving with no counters left does nothing.
 */
val BelligerentHatchling = card("Belligerent Hatchling") {
    manaCost = "{3}{R/W}"
    typeLine = "Creature — Elemental"
    power = 6
    toughness = 6
    oracleText = "First strike\n" +
        "This creature enters with four -1/-1 counters on it.\n" +
        "Whenever you cast a red spell, remove a -1/-1 counter from this creature.\n" +
        "Whenever you cast a white spell, remove a -1/-1 counter from this creature."

    keywords(Keyword.FIRST_STRIKE)

    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.MINUS_ONE_MINUS_ONE,
            count = 4,
            selfOnly = true
        )
    )

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.RED))
        effect = Effects.RemoveCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.WHITE))
        effect = Effects.RemoveCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "134"
        artist = "Steve Prescott"
        imageUri = "https://cards.scryfall.io/normal/front/7/2/72cdf36c-d8a2-4629-8f2a-d4ac86ac9320.jpg?1783942665"
        ruling("2008-08-01", "If you cast a spell that's both of the listed colors, both abilities will trigger. You'll remove a total of two -1/-1 counters from the Hatchling.")
        ruling("2008-08-01", "If there are no -1/-1 counters on it when the triggered ability resolves, the ability does nothing. There is no penalty for not being able to remove a counter.")
    }
}
