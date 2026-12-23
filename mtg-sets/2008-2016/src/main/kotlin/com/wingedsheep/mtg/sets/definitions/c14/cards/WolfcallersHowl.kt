package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val WolfcallersHowl = card("Wolfcaller's Howl") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, create X 2/2 green Wolf creature tokens, where X is the number " +
        "of your opponents with four or more cards in hand."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.CreateToken(
            count = DynamicAmounts.countPlayersWith(Player.EachOpponent, Conditions.CardsInHandAtLeast(4)),
            power = 2,
            toughness = 2,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Wolf"),
            imageUri = "https://cards.scryfall.io/normal/front/d/c/dce952a6-a5d2-4fb9-b66b-1852ab698ac6.jpg?1783938793",
        )
        description = "At the beginning of your upkeep, create X 2/2 green Wolf creature tokens, " +
            "where X is the number of your opponents with four or more cards in hand."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "52"
        artist = "Ralph Horsley"
        flavorText = "\"Knowledge is a stain that only instinct and ferocity can cleanse.\"\n—Drarg, wolfcaller"
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b01d5b48-09c6-4d93-b4d3-2a08f40611bf.jpg?1783938863"
        ruling("2014-11-07", "Use the number of opponents who have four or more cards in hand as the ability resolves to determine the value of X.")
    }
}
