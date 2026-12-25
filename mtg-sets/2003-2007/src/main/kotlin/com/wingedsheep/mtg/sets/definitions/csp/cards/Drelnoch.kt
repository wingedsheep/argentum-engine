package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Drelnoch
 * {4}{U}
 * Creature — Yeti Mutant
 * 3/3
 *
 * Whenever this creature becomes blocked, you may draw two cards.
 */
val Drelnoch = card("Drelnoch") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Yeti Mutant"
    oracleText = "Whenever this creature becomes blocked, you may draw two cards."
    power = 3
    toughness = 3

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked()
        effect = Effects.May(Effects.DrawCards(2))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "32"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "Adarkar's blank wastes make the mind wander—and stray thoughts are quickly caught and devoured."
        imageUri = "https://cards.scryfall.io/normal/front/9/5/954a1e9c-ed2f-4774-b2b7-166052a5c59a.jpg"
    }
}
