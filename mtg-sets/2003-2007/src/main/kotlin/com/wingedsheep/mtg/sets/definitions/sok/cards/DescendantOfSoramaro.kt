package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val DescendantOfSoramaro = card("Descendant of Soramaro") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 3
    oracleText = "{1}{U}: Look at the top X cards of your library, where X is the number of cards in your hand, then put them back in any order."

    activatedAbility {
        cost = Costs.Mana("{1}{U}")
        effect = Patterns.Library.lookAtTopAndReorder(DynamicAmounts.cardsInYourHand())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "33"
        artist = "Brian Despain"
        flavorText = "\"Soramaro speaks through me. Listen! And I will tell the wisdom of the ancestors.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b5217d17-3667-46c6-8fba-763197fb2970.jpg?1783944166"
    }
}
