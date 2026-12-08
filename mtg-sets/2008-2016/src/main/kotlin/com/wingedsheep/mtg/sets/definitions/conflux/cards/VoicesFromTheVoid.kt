package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Voices from the Void
 * {4}{B}
 * Sorcery
 * Domain — Target player discards a card for each basic land type among lands you control.
 *
 * Domain is an ability word; the count is [DynamicAmounts.domain], read on resolution.
 */
val VoicesFromTheVoid = card("Voices from the Void") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Domain — Target player discards a card for each basic land type among lands you control."

    spell {
        val player = target(Targets.Player)
        effect = Effects.Discard(DynamicAmounts.domain(), player)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "55"
        artist = "rk post"
        flavorText = "As Grixis collided with the rest of Alara, the worlds began to hear the hateful whispers of the forgotten dead."
        imageUri = "https://cards.scryfall.io/normal/front/f/a/faf285d7-c414-48ab-ad1f-1f49e586c278.jpg?1783942481"
    }
}
