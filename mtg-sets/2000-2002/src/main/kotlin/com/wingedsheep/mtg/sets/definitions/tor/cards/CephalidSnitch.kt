package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Cephalid Snitch — Torment #30
 * {1}{U} · Creature — Octopus Wizard · 1/1
 *
 * Sacrifice this creature: Target creature loses protection from black until end of turn.
 */
val CephalidSnitch = card("Cephalid Snitch") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Octopus Wizard"
    power = 1
    toughness = 1
    oracleText = "Sacrifice this creature: Target creature loses protection from black until end of turn."

    activatedAbility {
        cost = Costs.SacrificeSelf
        val creature = target(TargetFilter.Creature)
        effect = Effects.RemoveProtectionFromColor(Color.BLACK, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "30"
        artist = "Jerry Tiritilli"
        imageUri = "https://cards.scryfall.io/normal/front/3/3/33d989b2-0198-4e5b-8aad-ee939191dd28.jpg?1783945165"
    }
}
