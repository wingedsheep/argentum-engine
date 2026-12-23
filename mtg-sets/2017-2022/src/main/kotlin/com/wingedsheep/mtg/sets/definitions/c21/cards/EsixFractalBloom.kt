package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ReplaceTokenCreationWithAttachedCopy
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

val EsixFractalBloom = card("Esix, Fractal Bloom") {
    manaCost = "{4}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Fractal"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "The first time you would create one or more tokens during each of your turns, you may instead " +
        "choose a creature other than Esix and create that many tokens that are copies of that creature."

    keywords(Keyword.FLYING)

    replacementEffect(
        ReplaceTokenCreationWithAttachedCopy(
            chooseCopy = GameObjectFilter.Creature.notSourceItself(),
            restrictions = listOf(
                Conditions.IsYourTurn,
                Conditions.CompareAmounts(DynamicAmounts.tokensCreatedThisTurn(), ComparisonOperator.EQ, 0),
            ),
        )
    )

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "10"
        artist = "Chase Stone"
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9c381bc2-d26e-4d7e-9a0b-a8f7d2d802be.jpg?1783927611"
        ruling("2021-04-16", "This effect applies before anything that modifies how those tokens enter the battlefield.")
        ruling("2021-04-16", "If you choose not to apply the replacement effect, you will not get the choice to apply it again until your next turn.")
        ruling("2021-04-16", "If you choose a legendary creature, the copies will also be legendary. If this results in you controlling more than one legendary permanent with the same name, you'll put all but one of them into their owner's graveyard.")
        ruling("2021-04-16", "This effect can apply to any token, not just creature tokens. For example, you could replace creating a Treasure token with creating a copy of the chosen creature.")
        ruling("2021-04-16", "If you create one or more tokens during your turn, and then Esix comes under your control, the replacement effect won't apply to any tokens you create the rest of the turn. You'll have to wait until your next turn.")
    }
}
