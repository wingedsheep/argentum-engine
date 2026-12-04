package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Riddlesmith — Scars of Mirrodin #40
 * {1}{U} · Creature — Human Artificer · 2 / 1
 *
 * Whenever you cast an artifact spell, you may draw a card. If you do, discard a card.
 *
 * A cast trigger over [GameObjectFilter.Artifact] wrapping the draw-then-discard loot in one
 * [Effects.May] — accepting always draws and then discards, declining does neither.
 */
val Riddlesmith = card("Riddlesmith") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Artificer"
    power = 2
    toughness = 1
    oracleText = "Whenever you cast an artifact spell, you may draw a card. If you do, discard a card."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Artifact)
        effect = Effects.May(Patterns.Hand.loot())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "40"
        artist = "Eric Deschamps"
        flavorText = "The Neurok see the artificer as an archaeologist, clearing away falsehoods to see the truth hidden beneath."
        imageUri = "https://cards.scryfall.io/normal/front/0/8/08e25713-05ea-4eed-aa7f-5ca4e57a8152.jpg?1783941737"
    }
}
