package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Squall Drifter
 * {1}{W}
 * Snow Creature — Elemental
 * 1/1
 *
 * Flying
 * {W}, {T}: Tap target creature.
 */
val SquallDrifter = card("Squall Drifter") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Snow Creature — Elemental"
    oracleText = "Flying\n" +
        "{W}, {T}: Tap target creature."
    power = 1
    toughness = 1

    keywords(Keyword.FLYING)

    activatedAbility {
        val creature = target(TargetFilter.Creature)
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap)
        effect = Effects.Tap(creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "17"
        artist = "Joel Thomas"
        flavorText = "\"The scouts claim the cold has malice, and a mind. I begin to believe them. Impassable drifts seem to appear before us at every turn.\"\n—Aevar Borg, northern guide, journal entry"
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b3ecb728-4b54-47d0-bbef-d39e5f7d172f.jpg"
    }
}
