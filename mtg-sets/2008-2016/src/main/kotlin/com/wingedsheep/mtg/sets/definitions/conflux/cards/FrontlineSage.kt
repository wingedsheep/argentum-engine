package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Frontline Sage
 * {2}{U}
 * Creature — Human Wizard
 * 0/1
 * Exalted
 * {U}, {T}: Draw a card, then discard a card.
 */
val FrontlineSage = card("Frontline Sage") {
    manaCost = "{2}{U}"
    typeLine = "Creature — Human Wizard"
    power = 0
    toughness = 1
    oracleText = "Exalted (Whenever a creature you control attacks alone, that creature gets +1/+1 " +
        "until end of turn.)\n{U}, {T}: Draw a card, then discard a card."

    keywords(Keyword.EXALTED)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Tap)
        effect = Patterns.Hand.loot()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "28"
        artist = "Volkan Baǵa"
        flavorText = "The battle was won in the commander's head before the first weapon was drawn."
        imageUri = "https://cards.scryfall.io/normal/front/4/6/46acbabc-9d0a-4fba-9604-7d131c22cdeb.jpg?1783942488"
    }
}
