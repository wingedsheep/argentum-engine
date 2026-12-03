package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Tumble Magnet — Scars of Mirrodin #218
 * {3} · Artifact
 *
 * This artifact enters with three charge counters on it.
 * {T}, Remove a charge counter from this artifact: Tap target artifact or creature.
 */
val TumbleMagnet = card("Tumble Magnet") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "This artifact enters with three charge counters on it.\n" +
        "{T}, Remove a charge counter from this artifact: Tap target artifact or creature."

    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.CHARGE,
            count = 3,
            selfOnly = true
        )
    )

    activatedAbility {
        cost = Costs.Composite(
            Costs.Tap,
            Costs.RemoveCounterFromSelf(CounterType.CHARGE, 1)
        )
        val t = target(TargetFilter(GameObjectFilter.Artifact or GameObjectFilter.Creature))
        effect = Effects.Tap(t)
        description = "{T}, Remove a charge counter from this artifact: Tap target artifact or creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "218"
        artist = "Drew Baker"
        flavorText = "Magnetic devices that keep massive golems and structures standing can also be used for the opposite purpose."
        imageUri = "https://cards.scryfall.io/normal/front/e/6/e6478389-15be-405f-b755-108c942d72ec.jpg?1783941691"
    }
}
