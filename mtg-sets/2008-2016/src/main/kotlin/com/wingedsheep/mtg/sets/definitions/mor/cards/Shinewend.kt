package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Shinewend — Morningtide #23
 * {1}{W} · Creature — Elemental · 0/0
 *
 * Flying
 * This creature enters with a +1/+1 counter on it.
 * {1}{W}, Remove a +1/+1 counter from this creature: Destroy target enchantment.
 *
 * Removing its only counter is part of the cost, so the 0/0 dies to state-based actions before the
 * ability resolves — the enchantment is still destroyed.
 */
val Shinewend = card("Shinewend") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Elemental"
    power = 0
    toughness = 0
    oracleText = "Flying\n" +
        "This creature enters with a +1/+1 counter on it.\n" +
        "{1}{W}, Remove a +1/+1 counter from this creature: Destroy target enchantment."

    keywords(Keyword.FLYING)

    replacementEffect(EntersWithCounters(count = 1, selfOnly = true))

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{1}{W}"),
            Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE, 1),
        )
        val enchantment = target(TargetFilter.Enchantment)
        effect = Effects.Destroy(enchantment)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "23"
        artist = "Terese Nielsen"
        imageUri = "https://cards.scryfall.io/normal/front/8/5/85dbd4a4-2a6f-477a-a267-27859ad73369.jpg?1783942802"
    }
}
