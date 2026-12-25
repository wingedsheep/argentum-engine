package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val ThomilTheDestroyer = card("Thomil, the Destroyer") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Planeswalker — Thomil"
    oracleText = "+2: Create a 2/2 black Zombie creature token.\n" +
        "0: You may sacrifice a creature. If you do, add {B}{B}{B}.\n" +
        "−5: Create a Lord of the Pit token. (It's a {4}{B}{B}{B} 7/7 Demon creature with flying, trample, " +
        "and \"At the beginning of your upkeep, sacrifice another creature. If you can't, this token deals " +
        "7 damage to you.\")\n" +
        "Thomil, the Destroyer can be your commander."

    startingLoyalty = 4

    loyaltyAbility(2) {
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            creatureTypes = setOf("Zombie"),
            colors = setOf(Color.BLACK),
        )
    }

    loyaltyAbility(0) {
        effect = Effects.MayPay(Effects.SacrificeOwn(GameObjectFilter.Creature), Effects.AddMana(Color.BLACK, 3))
    }

    loyaltyAbility(-5) {
        effect = Effects.CreatePredefinedToken("Lord of the Pit")
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "Heonhwa"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/756e41ad-f181-4c1e-8ad6-970cee684582.jpg?1792739866"
    }
}
