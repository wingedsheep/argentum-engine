package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Survival Cache — Rise of the Eldrazi #48 (canonical printing)
 * {2}{W} · Sorcery
 *
 * You gain 2 life. Then if you have more life than an opponent, draw a card.
 * Rebound (If you cast this spell from your hand, exile it as it resolves. At the beginning of your
 * next upkeep, you may cast this card from exile without paying its mana cost.)
 *
 * "More life than an opponent" is existential over opponents, so the check compares your life
 * against the *least* opponent life total (Linvala, the Preserver's comparison, mirrored). It is
 * read after the life gain, at resolution.
 */
val SurvivalCache = card("Survival Cache") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "You gain 2 life. Then if you have more life than an opponent, draw a card.\n" +
        "Rebound (If you cast this spell from your hand, exile it as it resolves. At the beginning of your next upkeep, you may cast this card from exile without paying its mana cost.)"

    keywords(Keyword.REBOUND)

    spell {
        effect = Effects.GainLife(2) then
            Effects.If(
                Conditions.CompareAmounts(
                    DynamicAmounts.lifeTotal(Player.You),
                    ComparisonOperator.GT,
                    DynamicAmounts.leastAmongPlayers(DynamicAmounts.lifeTotal(Player.You), Player.EachOpponent)
                ),
                Effects.DrawCards(1)
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "48"
        artist = "Scott Chou"
        imageUri = "https://cards.scryfall.io/normal/front/4/3/4333f864-6b1c-4720-b2d6-490d5c7b31a1.jpg?1783942002"
        ruling(
            "2010-06-15",
            "In a Two-Headed Giant game, anything that cares about your life total checks the life total of your team. " +
                "If your team has 10 life and the opposing team has 11 when you cast Survival Cache, you gain 2 life " +
                "(your team goes to 12), and since 12 is greater than an opponent's 11, you draw a card."
        )
    }
}
