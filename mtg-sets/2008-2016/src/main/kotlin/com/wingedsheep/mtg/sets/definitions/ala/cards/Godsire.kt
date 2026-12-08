package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Godsire
 * {4}{R}{G}{G}{W}
 * Creature — Beast
 * 8 / 8
 * Vigilance
 * {T}: Create an 8/8 Beast creature token that's red, green, and white.
 *
 * A bare [Costs.Tap] activated ability over a single [Effects.CreateToken]. Vigilance means the
 * Godsire can attack and still tap for a Beast afterwards. The token is three-coloured, so it
 * carries its own TALA art via `imageUri` rather than relying on a colour-keyed token lookup.
 */
val Godsire = card("Godsire") {
    manaCost = "{4}{R}{G}{G}{W}"
    colorIdentity = "GRW"
    typeLine = "Creature — Beast"
    power = 8
    toughness = 8
    oracleText = "Vigilance\n" +
        "{T}: Create an 8/8 Beast creature token that's red, green, and white."

    keywords(Keyword.VIGILANCE)

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.CreateToken(
            power = 8,
            toughness = 8,
            colors = setOf(Color.RED, Color.GREEN, Color.WHITE),
            creatureTypes = setOf("Beast"),
            imageUri = "https://cards.scryfall.io/normal/front/a/7/a7382e4b-43dc-4b35-8a9e-ab886ea0a981.jpg?1783942524"
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "170"
        artist = "Jim Murray"
        flavorText = "\"Lay sacrifice to the godsire that it may spare us, but save some for his progeny who also will hunger.\"\n—Syeena, elvish godtoucher"
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e2539ff7-2b7d-47e3-bd77-3138a6c42d2b.jpg?1783942544"
    }
}
