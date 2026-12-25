package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Martyr of Spores
 * {G}
 * Creature — Human Shaman
 * 1/1
 *
 * {1}, Reveal X green cards from your hand, Sacrifice this creature: Target creature gets +X/+X
 * until end of turn.
 *
 * How many cards are revealed is X ([Costs.RevealX]); revealing none is legal.
 */
val MartyrOfSpores = card("Martyr of Spores") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Shaman"
    power = 1
    toughness = 1
    oracleText = "{1}, Reveal X green cards from your hand, Sacrifice this creature: Target creature gets +X/+X until end of turn."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{1}"),
            Costs.RevealX(GameObjectFilter.Any.withColor(Color.GREEN)),
            Costs.SacrificeSelf
        )
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(DynamicAmounts.xValue(), DynamicAmounts.xValue(), creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "113"
        artist = "Dan Murayama Scott"
        flavorText = "\"Weep not for me. I will rise with the spring's new growth.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/7/375fc47b-9a1b-4540-9c07-09e4e92ab974.jpg?1783943330"
        ruling("2006-07-15", "If one of the cards that’s revealed to pay the cost leaves its owner’s hand before the ability resolves, it stops being revealed, but the value of X is not affected.")
    }
}
