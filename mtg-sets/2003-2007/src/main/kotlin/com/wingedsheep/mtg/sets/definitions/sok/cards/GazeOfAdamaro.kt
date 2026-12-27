package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val GazeOfAdamaro = card("Gaze of Adamaro") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant — Arcane"
    oracleText = "Gaze of Adamaro deals damage to target player equal to the number of cards in that player's hand."

    spell {
        val t = target(Targets.Player)
        effect = Effects.DealDamage(DynamicAmounts.zone(t.asPlayer, Zone.HAND).count(), t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "98"
        artist = "Paolo Parente"
        flavorText = "Wherever it looked, it saw destruction—the wake of its own gaze."
        imageUri = "https://cards.scryfall.io/normal/front/4/4/44cab92a-54d8-496c-8a97-7f3448f5b1e9.jpg?1783944147"
    }
}
