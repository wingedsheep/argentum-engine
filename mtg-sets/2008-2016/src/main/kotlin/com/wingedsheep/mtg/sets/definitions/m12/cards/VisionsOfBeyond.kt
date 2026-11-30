package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Visions of Beyond
 * {U}
 * Instant
 * Draw a card. If a graveyard has twenty or more cards in it, draw three cards instead.
 *
 * "A graveyard" is any single player's graveyard, checked on resolution: the largest graveyard
 * among all players ([DynamicAmounts.greatestAmongPlayers] rebinds `Player.You` per player).
 */
val VisionsOfBeyond = card("Visions of Beyond") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Draw a card. If a graveyard has twenty or more cards in it, draw three cards instead."

    spell {
        val aGraveyardHasTwenty = Conditions.CompareAmounts(
            DynamicAmounts.greatestAmongPlayers(DynamicAmounts.zone(Player.You, Zone.GRAVEYARD).count()),
            ComparisonOperator.GTE,
            20,
        )
        effect = Effects.DrawCards(DynamicAmounts.conditional(aGraveyardHasTwenty, 3, 1))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "80"
        artist = "Terese Nielsen"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/75657d26-b0f8-4892-8684-533c103c921d.jpg?1783941085"
    }
}
