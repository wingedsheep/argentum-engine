package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Spore Burst
 * {3}{G}
 * Sorcery
 * Domain — Create a 1/1 green Saproling creature token for each basic land type among lands you control.
 *
 * The count is taken once, as the spell resolves. Conflux printed no Saproling token, so the token
 * falls through to the default art (as Tukatongue Thallid's does).
 */
val SporeBurst = card("Spore Burst") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Domain — Create a 1/1 green Saproling creature token for each basic land type among lands you control."

    spell {
        effect = Effects.CreateToken(
            count = DynamicAmounts.domain(),
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Saproling")
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "93"
        artist = "Daarken"
        flavorText = "Seeds from Jund don't drift gently on the wind. They get up and stampede."
        imageUri = "https://cards.scryfall.io/normal/front/9/2/92fab6e3-29a5-42e0-872e-5c2f4f72bfc5.jpg?1783942472"
        ruling(
            "2021-06-18",
            "Domain abilities count the number of basic land types among lands you control, not how many lands you control or how many of any type."
        )
        ruling(
            "2021-06-18",
            "The basic land types are Plains, Island, Swamp, Mountain, and Forest. Land types other than basic land types (such as Desert) don't contribute to domain abilities."
        )
    }
}
