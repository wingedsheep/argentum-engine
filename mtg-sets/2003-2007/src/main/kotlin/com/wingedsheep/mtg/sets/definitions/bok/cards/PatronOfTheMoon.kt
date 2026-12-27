package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility

val PatronOfTheMoon = card("Patron of the Moon") {
    manaCost = "{5}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Spirit"
    power = 5
    toughness = 4
    oracleText = "Moonfolk offering (You may cast this spell any time you could cast an instant by sacrificing a Moonfolk and paying the difference in mana costs between this and the sacrificed Moonfolk. Mana cost includes color.)\n" +
        "Flying\n" +
        "{1}: Put up to two land cards from your hand onto the battlefield tapped."

    keywordAbility(KeywordAbility.offering("Moonfolk"))

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{1}")
        effect = Patterns.Hand.putFromHand(filter = GameObjectFilter.Land, count = 2, entersTapped = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "45"
        artist = "Scott M. Fischer"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e5fcd6f-1653-44bf-a796-4c9ff9adf390.jpg?1783944204"
        ruling("2005-02-01", "You may put zero, one, or two lands onto the battlefield with Patron of the Moon’s ability. The number is determined as the ability resolves. You don’t need lands in hand to activate the ability.")
    }
}
