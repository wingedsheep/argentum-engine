package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val Seedtime = card("Seedtime") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Cast this spell only during your turn.\n" +
        "Take an extra turn after this one if an opponent cast a blue spell this turn."

    spell {
        castOnlyIf(Conditions.IsYourTurn)
        effect = Effects.If(
            Conditions.CompareAmounts(
                DynamicAmounts.spellsCastThisTurn(Player.EachOpponent, GameObjectFilter.Any.withColor(Color.BLUE)),
                ComparisonOperator.GTE,
                1,
            ),
            Effects.TakeExtraTurn(),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "130"
        artist = "Rebecca Guay"
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4ffd5c52-f260-400c-b088-8792282509a5.jpg"
        ruling("2004-10-04", "Check for an opposing blue spell when Seedtime resolves. A blue spell cast in response counts, even if it never resolves.")
    }
}
