package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.revealFromOpeningHand
import com.wingedsheep.sdk.model.Rarity

/**
 * Chancellor of the Dross — New Phyrexia #54
 * {4}{B}{B}{B} · Creature — Phyrexian Vampire · 6/6
 *
 * Like Chancellor of the Spires, the delayed trigger has no `fireOnPlayer`: "the first upkeep" is
 * the game's first upkeep, whoever's turn it is. [Effects.DrainLife] gains the life actually lost,
 * summed over all opponents.
 */
val ChancellorOfTheDross = card("Chancellor of the Dross") {
    manaCost = "{4}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Vampire"
    power = 6
    toughness = 6
    oracleText = "You may reveal this card from your opening hand. If you do, at the beginning of the " +
        "first upkeep, each opponent loses 3 life, then you gain life equal to the life lost this way.\n" +
        "Flying, lifelink"

    revealFromOpeningHand(
        Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            effect = Effects.DrainLife(3)
        )
    )

    keywords(Keyword.FLYING, Keyword.LIFELINK)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "54"
        artist = "Stephan Martiniere"
        imageUri = "https://cards.scryfall.io/normal/front/e/e/eec6d85e-6263-44b4-a91f-d51585c561c2.jpg?1783941316"
        ruling(
            "2021-03-19",
            "A player's \"opening hand\" is the hand of cards the player has after all players have taken " +
                "mulligans. If players have any cards in hand that allow actions to be taken with them from a " +
                "player's opening hand, the starting player takes all such actions first in any order, followed " +
                "by each other player in turn order. Then the first turn begins."
        )
    }
}
