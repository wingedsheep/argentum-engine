package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Seismic Assault — Exodus #101
 * {R}{R}{R} · Enchantment
 *
 * Discard a land card: This enchantment deals 2 damage to any target.
 */
val SeismicAssault = card("Seismic Assault") {
    manaCost = "{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Discard a land card: This enchantment deals 2 damage to any target."

    activatedAbility {
        cost = Costs.Discard(Filters.Land)
        val t = target(Targets.Any)
        effect = Effects.DealDamage(2, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "101"
        artist = "Dermot Power"
        flavorText = "The flowstone seemed for a moment to assume Greven's rage—it lunged like a wild beast at the *Weatherlight*."
        imageUri = "https://cards.scryfall.io/normal/front/c/c/cc494af5-4da4-43f5-a193-426ef84d80a7.jpg?1783946508"
    }
}
