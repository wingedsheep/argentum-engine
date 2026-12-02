package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.revealFromOpeningHand
import com.wingedsheep.sdk.model.Rarity

private const val GOBLIN_TOKEN_IMAGE =
    "https://cards.scryfall.io/normal/front/f/e/feeae905-e456-4598-b3de-b339397983bf.jpg?1783941286"

/**
 * Chancellor of the Forge — New Phyrexia #81
 * {4}{R}{R}{R} · Creature — Phyrexian Giant · 5/5
 *
 * Like the other Chancellors, the delayed trigger has no `fireOnPlayer`: "the first upkeep" is the
 * game's first upkeep, whoever's turn it is.
 */
val ChancellorOfTheForge = card("Chancellor of the Forge") {
    manaCost = "{4}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Phyrexian Giant"
    power = 5
    toughness = 5
    oracleText = "You may reveal this card from your opening hand. If you do, at the beginning of the " +
        "first upkeep, create a 1/1 red Phyrexian Goblin creature token with haste.\n" +
        "When this creature enters, create X 1/1 red Phyrexian Goblin creature tokens with haste, " +
        "where X is the number of creatures you control."

    revealFromOpeningHand(
        Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            effect = Effects.CreateToken(
                power = 1,
                toughness = 1,
                colors = setOf(Color.RED),
                creatureTypes = setOf("Phyrexian", "Goblin"),
                keywords = setOf(Keyword.HASTE),
                imageUri = GOBLIN_TOKEN_IMAGE
            )
        )
    )

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            count = DynamicAmounts.creaturesYouControl(),
            power = 1,
            toughness = 1,
            colors = setOf(Color.RED),
            creatureTypes = setOf("Phyrexian", "Goblin"),
            keywords = setOf(Keyword.HASTE),
            imageUri = GOBLIN_TOKEN_IMAGE
        )
        description = "When this creature enters, create X 1/1 red Phyrexian Goblin creature tokens with " +
            "haste, where X is the number of creatures you control."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "81"
        artist = "Chippy"
        imageUri = "https://cards.scryfall.io/normal/front/d/d/dd3520a7-a55f-4c00-b4f1-c1c154adfc8f.jpg?1783941309"
        ruling(
            "2021-03-19",
            "A player's \"opening hand\" is the hand of cards the player has after all players have taken " +
                "mulligans. If players have any cards in hand that allow actions to be taken with them from a " +
                "player's opening hand, the starting player takes all such actions first in any order, followed " +
                "by each other player in turn order. Then the first turn begins."
        )
        ruling(
            "2011-06-01",
            "The number of creature tokens you put onto the battlefield with the last ability is determined " +
                "when the ability resolves. If Chancellor of the Forge is still on the battlefield at that " +
                "time, it will be counted."
        )
    }
}
