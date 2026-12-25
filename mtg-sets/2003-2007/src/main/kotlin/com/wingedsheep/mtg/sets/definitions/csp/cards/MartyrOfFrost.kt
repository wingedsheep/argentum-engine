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
 * Martyr of Frost
 * {U}
 * Creature — Human Wizard
 * 1/1
 *
 * {2}, Reveal X blue cards from your hand, Sacrifice this creature: Counter target spell unless
 * its controller pays {X}.
 *
 * How many cards are revealed is X ([Costs.RevealX]); revealing none is legal.
 *
 * Scryfall lists a `psal` (Salvat 2005) printing dated before Coldsnap, but that is a regional box
 * product, so Coldsnap holds the canonical definition.
 */
val MartyrOfFrost = card("Martyr of Frost") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 1
    oracleText = "{2}, Reveal X blue cards from your hand, Sacrifice this creature: Counter target spell unless its controller pays {X}."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{2}"),
            Costs.RevealX(GameObjectFilter.Any.withColor(Color.BLUE)),
            Costs.SacrificeSelf
        )
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterUnlessDynamicPays(DynamicAmounts.xValue())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "40"
        artist = "Wayne England"
        flavorText = "\"Do not call the Balduvians barbaric. Their magic is as potent as it is primal.\"\n—Zur the Enchanter"
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b249136c-94d4-4f65-95a4-d45b4f20429b.jpg?1783943358"
        ruling("2006-07-15", "If one of the cards that’s revealed to pay the cost leaves its owner’s hand before the ability resolves, it stops being revealed, but the value of X is not affected.")
    }
}
