package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OboroEnvoy = card("Oboro Envoy") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Moonfolk Wizard"
    power = 1
    toughness = 3
    oracleText = "Flying\n" +
        "{2}, Return a land you control to its owner's hand: Target creature gets -X/-0 until end of turn, where X is the number of cards in your hand."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.ReturnToHand(GameObjectFilter.Land))
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(0 - DynamicAmounts.cardsInYourHand(), DynamicAmounts.fixed(0), t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "49"
        artist = "Rob Alexander"
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a0309dcb-6c13-4ffe-b44d-3b735c8277d2.jpg?1783944162"
        ruling("2005-06-01", "The X will usually include the land returned to pay the ability’s cost.")
        ruling("2005-06-01", "The errata makes the ability temporary. As printed, the effect didn’t end.")
    }
}
