package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Dementia Bat
 * {4}{B}
 * Creature — Phyrexian Bat
 * 2/2
 * Flying
 * {4}{B}, Sacrifice this creature: Target player discards two cards.
 */
val DementiaBat = card("Dementia Bat") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Bat"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "{4}{B}, Sacrifice this creature: Target player discards two cards."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}{B}"), Costs.SacrificeSelf)
        val t = target(Targets.Player)
        effect = Effects.Discard(2, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "55"
        artist = "Daarken"
        imageUri = "https://cards.scryfall.io/normal/front/7/2/72ae22c3-2dea-463e-894a-188657849909.jpg?1783941315"
    }
}
