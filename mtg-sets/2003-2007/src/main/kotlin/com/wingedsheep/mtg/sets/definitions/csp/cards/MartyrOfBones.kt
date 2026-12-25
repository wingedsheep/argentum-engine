package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Martyr of Bones
 * {B}
 * Creature — Human Wizard
 * 1/1
 *
 * {1}, Reveal X black cards from your hand, Sacrifice this creature: Exile up to X target
 * cards from a single graveyard.
 *
 * How many cards are revealed is X ([Costs.RevealX]), so the targets are chosen after the reveal.
 * "From a single graveyard" is the cross-target `sameOwner` constraint.
 */
val MartyrOfBones = card("Martyr of Bones") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 1
    oracleText = "{1}, Reveal X black cards from your hand, Sacrifice this creature: Exile up to X target cards from a single graveyard."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{1}"),
            Costs.RevealX(GameObjectFilter.Any.withColor(Color.BLACK)),
            Costs.SacrificeSelf
        )
        targets(
            TargetFilter.CardInGraveyard,
            optional = true,
            dynamicMaxCount = DynamicAmounts.xValue(),
            sameOwner = true
        )
        effect = Effects.ForEachTarget(
            Effects.Move(EffectTarget.ContextTarget(0), Zone.EXILE)
        )
        description = "{1}, Reveal X black cards from your hand, Sacrifice this creature: Exile up to X target " +
            "cards from a single graveyard."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "65"
        artist = "E. M. Gist"
        flavorText = "Puppeteered by Heidar's icy hand, they were sacrificed to the Frost Marsh to raise Haakon's army."
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8bba602e-5a81-4da2-99c0-6082f8a981e1.jpg?1783943347"
        ruling("2006-07-15", "If one of the cards that's revealed to pay the cost leaves its owner's hand before the ability resolves, it stops being revealed, but the value of X is not affected.")
    }
}
