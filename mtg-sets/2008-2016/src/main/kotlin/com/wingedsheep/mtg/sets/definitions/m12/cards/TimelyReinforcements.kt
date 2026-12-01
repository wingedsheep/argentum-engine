package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

private const val SOLDIER_TOKEN_IMAGE =
    "https://cards.scryfall.io/normal/front/7/c/7c2a26d0-2687-41f6-99b9-6ed4e5e8a5e4.jpg?1783941037"

/**
 * Timely Reinforcements
 * {2}{W}
 * Sorcery
 * If you have less life than an opponent, you gain 6 life. If you control fewer creatures than an
 * opponent, create three 1/1 white Soldier creature tokens.
 *
 * Two independent [Effects.If] clauses, each checked at resolution against every opponent (the
 * Sunset Revelry composition).
 */
val TimelyReinforcements = card("Timely Reinforcements") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "If you have less life than an opponent, you gain 6 life. If you control fewer " +
        "creatures than an opponent, create three 1/1 white Soldier creature tokens."

    spell {
        effect = Effects.If(
            condition = Conditions.LessLifeThanOpponent,
            then = Effects.GainLife(6)
        ) then Effects.If(
            condition = Conditions.OpponentControlsMoreCreatures,
            then = Effects.CreateToken(
                power = 1,
                toughness = 1,
                colors = setOf(Color.WHITE),
                creatureTypes = setOf("Soldier"),
                count = 3,
                imageUri = SOLDIER_TOKEN_IMAGE
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "40"
        artist = "Tomasz Jedruszek"
        flavorText = "The gods are not always kind, but they do have a soft spot for plucky underdogs."
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6ae4669c-e526-4c24-9c25-38cb5c5ef59b.jpg?1783941096"
        ruling("2011-09-22", "You compare life totals with each of your opponents when Timely Reinforcements resolves. At that time, if you have less life than an opponent, you'll gain 6 life. Similarly, you compare the number of creatures you control with the number of creatures each opponent controls when Timely Reinforcements resolves.")
        ruling("2011-09-22", "In a multiplayer game, you consider each opponent. If you have less life than one of your opponents and fewer creatures than one of your opponents (although this may be a different opponent), you'll get both bonuses.")
        ruling("2011-09-22", "In a Two-Headed Giant game, you'll compare your team's life total with the opposing team's life total. You'll then compare the number of creatures you control (ignoring creatures your teammate controls) to the number of creatures each opponent controls separately.")
    }
}
