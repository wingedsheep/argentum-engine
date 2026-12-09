package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Regal Force
 * {4}{G}{G}{G}
 * Creature — Elemental
 * 5/5
 * When this creature enters, draw a card for each green creature you control.
 *
 * The count is read on resolution and includes Regal Force itself.
 */
val RegalForce = card("Regal Force") {
    manaCost = "{4}{G}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elemental"
    power = 5
    toughness = 5
    oracleText = "When this creature enters, draw a card for each green creature you control."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(
            DynamicAmounts.battlefield(
                Player.You,
                GameObjectFilter.Creature.withColor(Color.GREEN)
            ).count()
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "74"
        artist = "Brandon Kitkouski"
        flavorText = "It rarely moves, standing stock still in its clearing. When it does stir, ravens stop their cawing and crickets their chirping. All of nature watches in awed silence."
        imageUri = "https://cards.scryfall.io/normal/front/6/7/674a694a-22b8-4fb8-b901-91d64564c0db.jpg"
    }
}
