package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Feudkiller's Verdict — Morningtide #9 (canonical printing)
 * {4}{W}{W} · Kindred Sorcery — Giant
 *
 * You gain 10 life. Then if you have more life than an opponent, create a 5/5 white Giant Warrior
 * creature token.
 *
 * "More life than an opponent" is existential over opponents, so the check compares your life
 * against the *least* opponent life total (Survival Cache's shape), read after the life gain.
 */
val FeudkillersVerdict = card("Feudkiller's Verdict") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Kindred Sorcery — Giant"
    oracleText = "You gain 10 life. Then if you have more life than an opponent, create a 5/5 white Giant Warrior creature token."

    spell {
        effect = Effects.GainLife(10) then
            Effects.If(
                Conditions.CompareAmounts(
                    DynamicAmounts.lifeTotal(Player.You),
                    ComparisonOperator.GT,
                    DynamicAmounts.leastAmongPlayers(DynamicAmounts.lifeTotal(Player.You), Player.EachOpponent)
                ),
                Effects.CreateToken(
                    power = 5,
                    toughness = 5,
                    colors = setOf(Color.WHITE),
                    creatureTypes = setOf("Giant", "Warrior"),
                    imageUri = "https://cards.scryfall.io/normal/front/0/6/0661166a-7d6c-4cba-8190-8d3eedf7f58c.jpg?1783942773"
                )
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "9"
        artist = "Dan Murayama Scott"
        flavorText = "\"There are all kinds of strengths, but if you have strength of soul, the others will follow.\"\n—Galanda Feudkiller"
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0a1fff8e-0379-4d56-b726-f5cc56e63d48.jpg?1783942807"
        ruling(
            "2013-06-07",
            "Feudkiller's Verdict doesn't target an opponent. If you have more life than any opponent when that part " +
                "of the effect happens, you'll put the token onto the battlefield."
        )
    }
}
