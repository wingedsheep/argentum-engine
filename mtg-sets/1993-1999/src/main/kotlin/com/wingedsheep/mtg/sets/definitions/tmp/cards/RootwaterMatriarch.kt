package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Rootwater Matriarch
 * {2}{U}{U}
 * Creature — Merfolk
 * 2/3
 * {T}: Gain control of target creature for as long as that creature is enchanted.
 *
 * Any creature is a legal target; if it isn't enchanted when the ability resolves, the duration
 * has already ended and nothing happens. Once it stops being enchanted, control reverts for good,
 * even if it is enchanted again later (CR 611.2b).
 */
val RootwaterMatriarch = card("Rootwater Matriarch") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk"
    power = 2
    toughness = 3
    oracleText = "{T}: Gain control of target creature for as long as that creature is enchanted."

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter.Creature)
        effect = Effects.GainControl(creature, Duration.WhileAffectedEnchanted)
        description = "{T}: Gain control of target creature for as long as that creature is enchanted."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "83"
        artist = "Randy Gallegos"
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ec46812d-0721-4e93-b1a7-1d38f477fab6.jpg"
    }
}
