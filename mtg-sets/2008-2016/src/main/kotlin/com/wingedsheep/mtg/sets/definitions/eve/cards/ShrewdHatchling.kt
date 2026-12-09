package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Shrewd Hatchling
 * {3}{U/R}
 * Creature — Elemental
 * 6/6
 *
 * This creature enters with four -1/-1 counters on it.
 * {U/R}: Target creature can't block this creature this turn.
 * Whenever you cast a blue spell, remove a -1/-1 counter from this creature.
 * Whenever you cast a red spell, remove a -1/-1 counter from this creature.
 *
 * The Hatchling cycle's shape (see Belligerent Hatchling), plus a pairwise evasion ability:
 * [Effects.CantBlock] with `attacker = EffectTarget.Self`, as on Screeching Griffin — the target
 * can still block other creatures.
 */
val ShrewdHatchling = card("Shrewd Hatchling") {
    manaCost = "{3}{U/R}"
    typeLine = "Creature — Elemental"
    power = 6
    toughness = 6
    oracleText = "This creature enters with four -1/-1 counters on it.\n" +
        "{U/R}: Target creature can't block this creature this turn.\n" +
        "Whenever you cast a blue spell, remove a -1/-1 counter from this creature.\n" +
        "Whenever you cast a red spell, remove a -1/-1 counter from this creature."

    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.MINUS_ONE_MINUS_ONE,
            count = 4,
            selfOnly = true
        )
    )

    activatedAbility {
        cost = Costs.Mana("{U/R}")
        val t = target(TargetFilter.Creature)
        effect = Effects.CantBlock(target = t, attacker = EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.BLUE))
        effect = Effects.RemoveCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.RED))
        effect = Effects.RemoveCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "112"
        artist = "Carl Frank"
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d0148ef2-d825-4425-b767-c74b406880fd.jpg?1783942669"
        ruling("2008-08-01", "If you cast a spell that's both of the listed colors, both abilities will trigger. You'll remove a total of two -1/-1 counters from the Hatchling.")
        ruling("2008-08-01", "If there are no -1/-1 counters on it when the triggered ability resolves, the ability does nothing. There is no penalty for not being able to remove a counter.")
    }
}
