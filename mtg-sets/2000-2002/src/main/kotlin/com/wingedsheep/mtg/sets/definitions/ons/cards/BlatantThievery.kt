package com.wingedsheep.mtg.sets.definitions.ons.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.OwnerDistribution

/**
 * Blatant Thievery
 * {4}{U}{U}{U}
 * Sorcery
 * For each opponent, gain control of target permanent that player controls.
 *
 * One target declaration distributed over the opponents by projected controller
 * ([OwnerDistribution.EXACTLY_ONE] with `distributeByController`, Sylvan Primordial's shape): one
 * target for each opponent who controls a permanent.
 */
val BlatantThievery = card("Blatant Thievery") {
    manaCost = "{4}{U}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "For each opponent, gain control of target permanent that player controls."

    spell {
        targets(
            TargetFilter.PermanentOpponentControls,
            ownerDistribution = OwnerDistribution.EXACTLY_ONE,
            distributeByController = true,
        )
        effect = Effects.ForEachTarget(Effects.GainControl(EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "71"
        artist = "Greg Staples"
        flavorText = "\"I'll leave subtlety to the rich.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/2/8284476c-a7c8-4a6c-8021-ee997e9270ce.jpg?1562925810"
    }
}
