package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val TraverseEternity = card("Traverse Eternity") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Draw cards equal to the greatest mana value among historic permanents you control. (Artifacts, " +
        "legendaries, and Sagas are historic.)"

    spell {
        effect = Effects.DrawCards(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent and GameObjectFilter.Historic).maxManaValue())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "60"
        artist = "Jeremy Paillotin"
        flavorText = "\"Know thine enemy. Admirable advice.\"\n—The Fourth Doctor"
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f6570c23-f135-4e81-9a4c-934c298a51ad.jpg?1783914663"
        ruling("2023-10-13", "If a historic permanent has an {X} in its mana cost, the value of {X} is 0 when determining the mana value of that permanent.")
    }
}
