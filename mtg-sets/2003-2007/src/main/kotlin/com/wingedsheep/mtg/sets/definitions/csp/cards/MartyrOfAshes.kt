package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Martyr of Ashes
 * {R}
 * Creature — Human Shaman
 * 1/1
 *
 * {2}, Reveal X red cards from your hand, Sacrifice this creature: This creature deals X damage to
 * each creature without flying.
 *
 * How many cards are revealed is X ([Costs.RevealX]); revealing none is legal.
 */
val MartyrOfAshes = card("Martyr of Ashes") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Shaman"
    power = 1
    toughness = 1
    oracleText = "{2}, Reveal X red cards from your hand, Sacrifice this creature: This creature deals X damage to each creature without flying."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{2}"),
            Costs.RevealX(GameObjectFilter.Any.withColor(Color.RED)),
            Costs.SacrificeSelf
        )
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreatures.withoutKeyword(Keyword.FLYING),
            Effects.DealDamage(DynamicAmounts.xValue(), EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "92"
        artist = "Ralph Horsley"
        flavorText = "She turns ash into flame and burns enemies to ash."
        imageUri = "https://cards.scryfall.io/normal/front/6/0/600a2cd2-166a-4fd8-838d-e513534b7cb0.jpg?1783943337"
        ruling("2006-07-15", "If one of the cards that's revealed to pay the cost leaves its owner's hand before the ability resolves, it stops being revealed, but the value of X is not affected.")
    }
}
