package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction

/**
 * Augur il-Vec
 * {1}{W}
 * Creature — Human Cleric
 * 1/3
 *
 * Shadow (This creature can block or be blocked by only creatures with shadow.)
 * Sacrifice this creature: You gain 4 life. Activate only during your upkeep.
 */
val AugurIlVec = card("Augur il-Vec") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 3
    oracleText = "Shadow (This creature can block or be blocked by only creatures with shadow.)\n" +
        "Sacrifice this creature: You gain 4 life. Activate only during your upkeep."

    keywords(Keyword.SHADOW)

    activatedAbility {
        cost = Costs.SacrificeSelf
        restrictions = listOf(
            ActivationRestriction.All(
                ActivationRestriction.OnlyDuringYourTurn,
                ActivationRestriction.DuringStep(Step.UPKEEP)
            )
        )
        effect = Effects.GainLife(4)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "2"
        artist = "Daren Bader"
        flavorText = "\"If it would end this exile, my life is yours.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1c1fdf86-22aa-4c18-a971-8ff1fd8b3de1.jpg"
    }
}
