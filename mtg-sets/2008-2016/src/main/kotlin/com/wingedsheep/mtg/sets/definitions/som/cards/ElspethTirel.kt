package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Elspeth Tirel - {3}{W}{W}
 * Legendary Planeswalker — Elspeth
 * Starting Loyalty: 4
 *
 * +2: You gain 1 life for each creature you control.
 * −2: Create three 1/1 white Soldier creature tokens.
 * −5: Destroy all other permanents except for lands and tokens.
 */
val ElspethTirel = card("Elspeth Tirel") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Planeswalker — Elspeth"
    startingLoyalty = 4
    oracleText = "+2: You gain 1 life for each creature you control.\n" +
        "−2: Create three 1/1 white Soldier creature tokens.\n" +
        "−5: Destroy all other permanents except for lands and tokens."

    // +2: You gain 1 life for each creature you control.
    loyaltyAbility(+2) {
        effect = Effects.GainLife(DynamicAmounts.creaturesYouControl())
    }

    // −2: Create three 1/1 white Soldier creature tokens.
    loyaltyAbility(-2) {
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Soldier"),
            count = 3
        )
    }

    // −5: Destroy all other permanents except for lands and tokens.
    loyaltyAbility(-5) {
        effect = Effects.DestroyAll(GameObjectFilter.NonlandPermanent.nontoken().notSourceItself())
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "6"
        artist = "Michael Komarck"
        imageUri = "https://cards.scryfall.io/normal/front/e/b/ebe9116e-7b04-4f2a-aa67-89a42c6e1801.jpg?1783941746"
    }
}
