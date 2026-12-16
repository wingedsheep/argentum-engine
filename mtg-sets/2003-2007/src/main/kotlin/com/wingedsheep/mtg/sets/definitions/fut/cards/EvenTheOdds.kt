package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Even the Odds
 * {2}{W}
 * Instant
 * Cast this spell only if you control fewer creatures than each opponent.
 * Create three 1/1 white Soldier creature tokens.
 *
 * "Fewer than each opponent" is universal: your creature count must sit below every opponent's,
 * i.e. below the opponent who controls the fewest — `creaturesYouControl() <
 * leastAmongPlayers(creaturesYouControl(), EachOpponent)`, which rebinds "you" to each opponent
 * as it measures. It is a cast restriction only; per the ruling the count isn't rechecked on
 * resolution.
 */
val EvenTheOdds = card("Even the Odds") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Cast this spell only if you control fewer creatures than each opponent.\n" +
        "Create three 1/1 white Soldier creature tokens."

    spell {
        castOnlyIf(
            Conditions.CompareAmounts(
                DynamicAmounts.creaturesYouControl(),
                ComparisonOperator.LT,
                DynamicAmounts.leastAmongPlayers(DynamicAmounts.creaturesYouControl(), Player.EachOpponent)
            )
        )
        effect = Effects.CreateToken(
            count = 3,
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Soldier"),
            imageUri = "https://cards.scryfall.io/normal/front/a/5/a58c2fc3-c07f-4f06-a9d5-1d0fe3dbde1f.jpg?1789737284"
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "6"
        artist = "Shishizaru"
        flavorText = "\"They who fall singing the battle hymn of Benalia go not unavenged.\"\n" +
            "—Adom Capashen, Benalish commander"
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f704cd76-dca8-4526-b03f-7e3753d8fbb5.jpg?1783943129"
        ruling("2007-05-01", "It doesn't matter how many creatures you control as Even the Odds resolves.")
    }
}
