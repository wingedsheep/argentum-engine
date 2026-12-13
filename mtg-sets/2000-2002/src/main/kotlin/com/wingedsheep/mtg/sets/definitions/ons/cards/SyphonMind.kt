package com.wingedsheep.mtg.sets.definitions.ons.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Syphon Mind
 * {3}{B}
 * Sorcery
 * Each other player discards a card. You draw a card for each card discarded this way.
 */
val SyphonMind = card("Syphon Mind") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    val text = "Each other player discards a card. You draw a card for each card discarded this way."

    oracleText = text
    spell {
        effect = Effects.Pipeline(descriptionOverride = text) {
            val discarded = discardTogether(Player.EachOtherPlayer)
            run(Effects.DrawCards(discarded.count))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "175"
        artist = "Jeff Easley"
        flavorText = "When tempers run high, it's easy to lose your head."
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0b0d8543-78c9-4d7f-b45e-44ecf023d276.jpg?1783945062"
    }
}
