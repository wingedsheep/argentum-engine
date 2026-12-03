package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Phyrexian Hydra — Mirrodin Besieged #85
 * {3}{G}{G} · Creature — Phyrexian Hydra · 7/7
 *
 * Infect
 * If damage would be dealt to this creature, prevent that damage. Put a -1/-1 counter on this
 * creature for each 1 damage prevented this way.
 *
 * A prevention effect (Vigor's shape, pointed at itself), not Phytohydra's "instead" replacement:
 * the counters are the rest of the prevention ([PreventDamage.onPrevented]) and count only the
 * damage actually prevented, so damage that can't be prevented is dealt normally and places no
 * counters (2011-06-01 ruling).
 */
val PhyrexianHydra = card("Phyrexian Hydra") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Phyrexian Hydra"
    power = 7
    toughness = 7
    oracleText = "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)\n" +
        "If damage would be dealt to this creature, prevent that damage. Put a -1/-1 counter on this creature for each 1 damage prevented this way."

    keywords(Keyword.INFECT)

    replacementEffect(
        PreventDamage(
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.Self),
            onPrevented = Effects.AddDynamicCounters(
                CounterType.MINUS_ONE_MINUS_ONE, DynamicAmounts.preventedDamage(), EffectTarget.Self
            )
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "85"
        artist = "Mike Bierek"
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cb135aa1-9f46-4d60-a1a4-97aa0e852ced.jpg?1783941374"
        ruling("2011-06-01", "If multiple damage prevention effects, including Phyrexian Hydra’s, are attempting to prevent damage that would be dealt to Phyrexian Hydra, its controller chooses which to apply.")
        ruling("2011-06-01", "If damage dealt to Phyrexian Hydra can’t be prevented (due to Leyline of Punishment, for example), it will be dealt as normal and won’t cause Phyrexian Hydra to put -1/-1 counters on itself.")
    }
}
