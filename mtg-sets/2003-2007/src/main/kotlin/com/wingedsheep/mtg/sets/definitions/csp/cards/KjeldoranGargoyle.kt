package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Kjeldoran Gargoyle
 * {5}{W}
 * Creature — Gargoyle
 * 3/3
 *
 * Flying, first strike
 * Whenever this creature deals damage, you gain that much life.
 */
val KjeldoranGargoyle = card("Kjeldoran Gargoyle") {
    manaCost = "{5}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Gargoyle"
    oracleText = "Flying, first strike\n" +
        "Whenever this creature deals damage, you gain that much life."
    power = 3
    toughness = 3

    keywords(Keyword.FLYING, Keyword.FIRST_STRIKE)

    triggeredAbility {
        trigger = Triggers.self.dealsDamage()
        effect = Effects.GainLife(DynamicAmounts.triggerDamageAmount())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "10"
        artist = "Marcelo Vignali"
        flavorText = "The gargoyles were taken from the walls of flooded Kjeldoran cities and brought upland to guard the outposts of New Argive."
        imageUri = "https://cards.scryfall.io/normal/front/4/8/484a4892-fba0-459d-9e72-e82f7e079d78.jpg"
    }
}
