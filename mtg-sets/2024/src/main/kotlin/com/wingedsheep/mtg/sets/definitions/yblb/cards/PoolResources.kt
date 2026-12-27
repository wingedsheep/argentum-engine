package com.wingedsheep.mtg.sets.definitions.yblb.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.gift
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GiftKind

val PoolResources = card("Pool Resources") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Gift a tapped Fish\n" +
        "Draw two cards. If the gift was promised, seek two nonland cards instead."

    gift(GiftKind.TAPPED_FISH)

    spell {
        effect = Effects.If(
            Conditions.GiftWasPromised,
            Patterns.Library.seek(GameObjectFilter.Nonland, count = 2),
            Effects.DrawCards(2)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "6"
        artist = "Michele Giorgi"
        flavorText = "\"We frogfolk can foresee many things, including your need for help.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0fb016bd-8933-4f78-9ea0-5b9f08021556.jpg?1793865926"
    }
}
