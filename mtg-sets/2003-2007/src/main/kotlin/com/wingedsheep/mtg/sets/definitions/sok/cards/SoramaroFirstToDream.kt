package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SoramaroFirstToDream = card("Soramaro, First to Dream") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Spirit"
    oracleText = "Flying\n" +
        "Soramaro's power and toughness are each equal to the number of cards in your hand.\n" +
        "{4}, Return a land you control to its owner's hand: Draw a card."

    dynamicStats(DynamicAmounts.cardsInYourHand())
    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.ReturnToHand(GameObjectFilter.Land))
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "58"
        artist = "Brian Despain"
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e56de23d-7281-42f9-afce-7a81438dae5d.jpg?1783944159"
    }
}
