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
 * Voracious Hatchling
 * {3}{W/B}
 * Creature — Elemental
 * 6/6
 *
 * Lifelink
 * This creature enters with four -1/-1 counters on it.
 * Whenever you cast a white spell, remove a -1/-1 counter from this creature.
 * Whenever you cast a black spell, remove a -1/-1 counter from this creature.
 *
 * The Hatchling cycle's shape (see Belligerent Hatchling) with lifelink.
 */
val VoraciousHatchling = card("Voracious Hatchling") {
    manaCost = "{3}{W/B}"
    typeLine = "Creature — Elemental"
    power = 6
    toughness = 6
    oracleText = "Lifelink\n" +
        "This creature enters with four -1/-1 counters on it.\n" +
        "Whenever you cast a white spell, remove a -1/-1 counter from this creature.\n" +
        "Whenever you cast a black spell, remove a -1/-1 counter from this creature."

    keywords(Keyword.LIFELINK)

    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.MINUS_ONE_MINUS_ONE,
            count = 4,
            selfOnly = true
        )
    )

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.WHITE))
        effect = Effects.RemoveCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.BLACK))
        effect = Effects.RemoveCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "97"
        artist = "Jeremy Enecio"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b66b1a84-ab15-48d8-909c-08116dc71c76.jpg?1783942673"
        ruling("2008-08-01", "If you cast a spell that's both of the listed colors, both abilities will trigger. You'll remove a total of two -1/-1 counters from the Hatchling.")
        ruling("2008-08-01", "If there are no -1/-1 counters on it when the triggered ability resolves, the ability does nothing. There is no penalty for not being able to remove a counter.")
    }
}
