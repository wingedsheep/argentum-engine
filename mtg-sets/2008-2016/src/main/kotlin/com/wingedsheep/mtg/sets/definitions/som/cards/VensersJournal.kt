package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.NoMaximumHandSize

/**
 * Venser's Journal — Scars of Mirrodin #220
 * {5} · Artifact — Book
 *
 * You have no maximum hand size.
 * At the beginning of your upkeep, you gain 1 life for each card in your hand.
 *
 * The hand count is read on resolution (Gerrard's Wisdom's [DynamicAmounts.cardsInYourHand]).
 */
val VensersJournal = card("Venser's Journal") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact — Book"
    oracleText = "You have no maximum hand size.\n" +
        "At the beginning of your upkeep, you gain 1 life for each card in your hand."

    staticAbility {
        ability = NoMaximumHandSize()
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.GainLife(DynamicAmounts.cardsInYourHand())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "220"
        artist = "Christopher Moeller"
        flavorText = "A Planeswalker's chronicle spans worlds and civilizations, each page a lifetime."
        imageUri = "https://cards.scryfall.io/normal/front/2/7/2763643d-5b53-49d0-bc3d-5626bf00f3f4.jpg?1783941691"
    }
}
