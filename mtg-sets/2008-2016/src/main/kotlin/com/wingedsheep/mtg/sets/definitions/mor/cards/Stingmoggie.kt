package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Stingmoggie — Morningtide #106
 * {3}{R} · Creature — Elemental · 0/0
 *
 * This creature enters with two +1/+1 counters on it.
 * {3}{R}, Remove a +1/+1 counter from this creature: Destroy target artifact or land.
 *
 * The Shinewend shape: removing the counter is part of the cost, so the last activation kills the
 * 0/0 to state-based actions while the ability still resolves.
 */
val Stingmoggie = card("Stingmoggie") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    power = 0
    toughness = 0
    oracleText = "This creature enters with two +1/+1 counters on it.\n" +
        "{3}{R}, Remove a +1/+1 counter from this creature: Destroy target artifact or land."

    replacementEffect(EntersWithCounters(count = 2, selfOnly = true))

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{3}{R}"),
            Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE, 1),
        )
        val permanent = target(TargetFilter.ArtifactOrLand)
        effect = Effects.Destroy(permanent)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "106"
        artist = "Omar Rayyan"
        flavorText = "A path vexed by the stingmoggie was probably the wrong path anyhow."
        imageUri = "https://cards.scryfall.io/normal/front/2/7/27e0fdb4-187a-4178-a702-884bef9e029d.jpg?1783942783"
    }
}
