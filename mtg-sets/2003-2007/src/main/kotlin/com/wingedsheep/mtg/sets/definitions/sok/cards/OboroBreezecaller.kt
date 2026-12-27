package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OboroBreezecaller = card("Oboro Breezecaller") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Moonfolk Wizard"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "{2}, Return a land you control to its owner's hand: Untap target land."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.ReturnToHand(GameObjectFilter.Land))
        val t = target(TargetFilter.Land)
        effect = Effects.Untap(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "48"
        artist = "Rebecca Guay"
        flavorText = "\"I feel their unnatural influence in the weary, weeping land. Do they care nothing for the creatures who walk below their clouds?\"\n—Eight-and-a-Half-Tails"
        imageUri = "https://cards.scryfall.io/normal/front/a/3/a382a9b8-0b19-46c2-a547-a22d6e23d0ac.jpg?1783944162"
    }
}
