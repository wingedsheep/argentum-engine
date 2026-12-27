package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.dsl.Targets


/**
 * Unhinge
 * {2}{B}
 * Sorcery
 * Target player discards a card.
 * Draw a card.
 */
val Unhinge = card("Unhinge") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player discards a card.\nDraw a card."
    spell {
        val t = target(Targets.Player)
        effect = Patterns.Hand.discardCards(1, t) then Effects.DrawCards(1)
    }
    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "87"
        artist = "Keith Garletts"
        flavorText = "\"Don't let your mind wander—it might not come back.\"\n—Braids, dementia summoner"
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b89deafd-cb7c-4da7-ab9b-8f795554a705.jpg"
    }
}
