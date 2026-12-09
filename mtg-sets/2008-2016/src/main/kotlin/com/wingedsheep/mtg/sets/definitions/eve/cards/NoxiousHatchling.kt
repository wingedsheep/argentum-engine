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
 * Noxious Hatchling
 * {3}{B/G}
 * Creature — Elemental
 * 6/6
 *
 * This creature enters with four -1/-1 counters on it.
 * Wither (This deals damage to creatures in the form of -1/-1 counters.)
 * Whenever you cast a black spell, remove a -1/-1 counter from this creature.
 * Whenever you cast a green spell, remove a -1/-1 counter from this creature.
 *
 * Same shape as Belligerent Hatchling, the cycle's template: an [EntersWithCounters]
 * self-replacement for the four counters, then one `Triggers.you.casts(GameObjectFilter.Any.withColor(...))` trigger per hybrid colour, each
 * removing one -1/-1 counter from `EffectTarget.Self`. A spell that is both colours triggers both
 * abilities (two counters come off), and a trigger resolving with no counters left does nothing.
 */
val NoxiousHatchling = card("Noxious Hatchling") {
    manaCost = "{3}{B/G}"
    typeLine = "Creature — Elemental"
    power = 6
    toughness = 6
    oracleText = "This creature enters with four -1/-1 counters on it.\n" +
        "Wither (This deals damage to creatures in the form of -1/-1 counters.)\n" +
        "Whenever you cast a black spell, remove a -1/-1 counter from this creature.\n" +
        "Whenever you cast a green spell, remove a -1/-1 counter from this creature."

    keywords(Keyword.WITHER)

    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.MINUS_ONE_MINUS_ONE,
            count = 4,
            selfOnly = true
        )
    )

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.BLACK))
        effect = Effects.RemoveCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.GREEN))
        effect = Effects.RemoveCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "124"
        artist = "Nils Hamm"
        imageUri = "https://cards.scryfall.io/normal/front/8/9/898fd93f-05f2-4523-a3f5-18b48a7365a2.jpg?1783942667"
        ruling("2008-08-01", "If you cast a spell that's both of the listed colors, both abilities will trigger. You'll remove a total of two -1/-1 counters from the Hatchling.")
        ruling("2008-08-01", "If there are no -1/-1 counters on it when the triggered ability resolves, the ability does nothing. There is no penalty for not being able to remove a counter.")
    }
}
