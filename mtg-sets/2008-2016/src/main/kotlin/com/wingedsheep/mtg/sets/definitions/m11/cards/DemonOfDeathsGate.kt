package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost

/**
 * Demon of Death's Gate
 * {6}{B}{B}{B}
 * Creature — Demon
 * 9/9
 *
 * You may pay 6 life and sacrifice three black creatures rather than pay this spell's mana cost.
 * Flying, trample
 *
 * The alternative cost is a [SelfAlternativeCost] of {0} plus both the 6 life and the three black
 * creatures (Snuff Out's life leg, Fireblast's counted-sacrifice leg). Its mana value stays 9.
 */
val DemonOfDeathsGate = card("Demon of Death's Gate") {
    manaCost = "{6}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Demon"
    power = 9
    toughness = 9
    oracleText = "You may pay 6 life and sacrifice three black creatures rather than pay this spell's mana cost.\n" +
        "Flying, trample"

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        additionalCosts = listOf(
            Costs.additional.PayLife(6),
            Costs.additional.SacrificePermanent(GameObjectFilter.Creature.withColor(Color.BLACK), count = 3),
        )
    )

    keywords(Keyword.FLYING, Keyword.TRAMPLE)

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "92"
        artist = "Vance Kovacs"
        flavorText = "The locks on the cages of the damned are opened with keys of marrow, sinew, and blood."
        imageUri = "https://cards.scryfall.io/normal/front/5/7/57fab4fc-c8de-47ef-a717-3adb58c2f5b6.jpg?1783941817"
    }
}
