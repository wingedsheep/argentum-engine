package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.levelStriation
import com.wingedsheep.sdk.dsl.levelUp
import com.wingedsheep.sdk.model.Rarity

/**
 * Lighthouse Chronologist
 * {1}{U}
 * Creature — Human Wizard
 * 1/3
 *
 * Level up {U} ({U}: Put a level counter on this. Level up only as a sorcery.)
 * LEVEL 4-6 — 2/4
 * LEVEL 7+ — 3/5, "At the beginning of each end step, if it's not your turn, take an extra turn
 * after this one."
 */
val LighthouseChronologist = card("Lighthouse Chronologist") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    oracleText = "Level up {U} ({U}: Put a level counter on this. Level up only as a sorcery.)\n" +
        "LEVEL 4-6\n2/4\n" +
        "LEVEL 7+\n3/5\nAt the beginning of each end step, if it's not your turn, take an extra turn after this one."
    power = 1
    toughness = 3

    levelUp("{U}")
    levelStriation(4, 6, power = 2, toughness = 4)
    levelStriation(7, power = 3, toughness = 5) {
        triggeredAbility {
            trigger = Triggers.anyPlayer.beginningOf(Step.END)
            interveningIf = Conditions.IsNotYourTurn
            effect = Effects.TakeExtraTurn()
            description = "At the beginning of each end step, if it's not your turn, take an extra turn after this one."
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "75"
        artist = "Steven Belledin"
        imageUri = "https://cards.scryfall.io/normal/front/3/0/3087f7e7-9163-45b5-907d-7667c1075a74.jpg?1783941994"
        ruling("2010-06-15", "In a two-player game, if you have a level 7 Lighthouse Chronologist and there are no other extra-turn effects, the game will proceed like this (with extra turns in brackets): your turn, your opponent's turn, [your turn], your turn, your opponent's turn, [your turn], your turn, your opponent's turn, and so on.")
        ruling("2010-06-15", "The effects of multiple level 7 Lighthouse Chronologists are cumulative. If you control two of them in a two-player game, you'll take three turns for each turn your opponent takes.")
        ruling("2010-06-15", "A creature's level is based on how many level counters it has on it, not how many times its level up ability has been activated or has resolved.")
    }
}
