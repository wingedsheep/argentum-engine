package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearth
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

/**
 * Hell's Thunder
 * {1}{R}{R}
 * Creature — Elemental
 * 4/4
 * Flying, haste
 * At the beginning of the end step, sacrifice this creature.
 * Unearth {4}{R}
 */
val HellsThunder = card("Hell's Thunder") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    power = 4
    toughness = 4
    oracleText = "Flying, haste\nAt the beginning of the end step, sacrifice this creature.\n" +
        "Unearth {4}{R} ({4}{R}: Return this card from your graveyard to the battlefield. It gains haste. " +
        "Exile it at the beginning of the next end step or if it would leave the battlefield. " +
        "Unearth only as a sorcery.)"

    keywords(Keyword.FLYING, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        effect = SacrificeSelfEffect
    }

    unearth("{4}{R}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "103"
        artist = "Karl Kopinski"
        imageUri = "https://cards.scryfall.io/normal/front/8/4/848f6c49-0913-4f12-886d-8b6defe8bfab.jpg?1783942560"
    }
}
