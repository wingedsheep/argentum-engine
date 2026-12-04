package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Quicksilver Gargantuan
 * {5}{U}{U}
 * Creature — Shapeshifter
 * 7/7
 * You may have this creature enter as a copy of any creature on the battlefield, except it's 7/7.
 *
 * The 7/7 is part of the copy effect, so it's a copiable value (a later clone of the Gargantuan is
 * 7/7 too) and it replaces a copied characteristic-defining P/T (copying a Nightmare stays 7/7).
 */
val QuicksilverGargantuan = card("Quicksilver Gargantuan") {
    manaCost = "{5}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Shapeshifter"
    power = 7
    toughness = 7
    oracleText = "You may have this creature enter as a copy of any creature on the battlefield, except it's 7/7."

    replacementEffect(
        EntersAsCopy(
            optional = true,
            copyFilter = GameObjectFilter.Creature,
            powerOverride = 7,
            toughnessOverride = 7,
        )
    )

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "39"
        artist = "Steven Belledin"
        flavorText = "\"You know you have achieved true power if the sea itself seeks to emulate your greatness.\"\n—Vy Covalt, Neurok agent"
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b83f5aea-80f2-4f3d-8508-9619413e0087.jpg?1783941738"
        ruling(
            "2011-06-01",
            "If the chosen creature has a characteristic-defining ability that sets its power and/or toughness, " +
                "that ability will not be copied. For example, if Quicksilver Gargantuan copies a Nightmare, it will " +
                "not gain the ability that sets its power and toughness to the number of Swamps you control. As such, " +
                "it will remain a 7/7.",
        )
        ruling(
            "2011-01-01",
            "You can choose not to copy anything. In that case, Quicksilver Gargantuan simply enters as a 7/7 creature.",
        )
    }
}
