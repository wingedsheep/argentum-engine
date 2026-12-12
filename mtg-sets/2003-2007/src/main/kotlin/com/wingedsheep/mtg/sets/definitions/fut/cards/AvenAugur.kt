package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Aven Augur
 * {3}{U}
 * Creature — Bird Wizard
 * 2/2
 *
 * Flying
 * Sacrifice this creature: Return up to two target creatures to their owners' hands. Activate only during your upkeep.
 */
val AvenAugur = card("Aven Augur") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Bird Wizard"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Sacrifice this creature: Return up to two target creatures to their owners' hands. Activate only during your upkeep."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.SacrificeSelf
        restrictions = listOf(
            ActivationRestriction.All(
                ActivationRestriction.OnlyDuringYourTurn,
                ActivationRestriction.DuringStep(Step.UPKEEP)
            )
        )
        targets(TargetFilter.Creature, count = 2, optional = true)
        effect = Effects.ForEachTarget(Effects.ReturnToHand(EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "32"
        artist = "Dan Murayama Scott"
        flavorText = "\"I have seen the future. It does not include you.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/7/c7599618-cbd9-4013-b0a5-4ba77fd52ab4.jpg"
    }
}
