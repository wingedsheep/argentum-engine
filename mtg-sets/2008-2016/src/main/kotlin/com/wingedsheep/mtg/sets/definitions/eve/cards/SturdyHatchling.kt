package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Sturdy Hatchling
 * {3}{G/U}
 * Creature — Elemental
 * 6/6
 *
 * This creature enters with four -1/-1 counters on it.
 * {G/U}: This creature gains shroud until end of turn.
 * Whenever you cast a green spell, remove a -1/-1 counter from this creature.
 * Whenever you cast a blue spell, remove a -1/-1 counter from this creature.
 *
 * The Hatchling cycle's shape (see Belligerent Hatchling), plus a self-granted shroud.
 */
val SturdyHatchling = card("Sturdy Hatchling") {
    manaCost = "{3}{G/U}"
    typeLine = "Creature — Elemental"
    power = 6
    toughness = 6
    oracleText = "This creature enters with four -1/-1 counters on it.\n" +
        "{G/U}: This creature gains shroud until end of turn. (It can't be the target of spells or abilities.)\n" +
        "Whenever you cast a green spell, remove a -1/-1 counter from this creature.\n" +
        "Whenever you cast a blue spell, remove a -1/-1 counter from this creature."

    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.MINUS_ONE_MINUS_ONE,
            count = 4,
            selfOnly = true
        )
    )

    activatedAbility {
        cost = Costs.Mana("{G/U}")
        effect = Effects.GrantKeyword(Keyword.SHROUD, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.GREEN))
        effect = Effects.RemoveCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.BLUE))
        effect = Effects.RemoveCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "163"
        artist = "Darrell Riche"
        imageUri = "https://cards.scryfall.io/normal/front/e/4/e41330e2-c6e8-47af-831d-b2d2bd1d06a3.jpg?1783942658"
        ruling("2008-08-01", "If you cast a spell that's both of the listed colors, both abilities will trigger. You'll remove a total of two -1/-1 counters from the Hatchling.")
        ruling("2008-08-01", "If there are no -1/-1 counters on it when the triggered ability resolves, the ability does nothing. There is no penalty for not being able to remove a counter.")
    }
}
