package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Kamahl's Sledge — Torment #102
 * {5}{R}{R} · Sorcery
 *
 * Kamahl's Sledge deals 4 damage to target creature.
 * Threshold — If there are seven or more cards in your graveyard, instead Kamahl's Sledge deals 4 damage
 * to that creature and 4 damage to that creature's controller.
 *
 * The creature is the only target. If it's illegal as the spell would resolve, its controller isn't dealt
 * damage either (CR 608.2b).
 */
val KamahlsSledge = card("Kamahl's Sledge") {
    manaCost = "{5}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Kamahl's Sledge deals 4 damage to target creature.\n" +
        "Threshold — If there are seven or more cards in your graveyard, instead Kamahl's Sledge deals 4 " +
        "damage to that creature and 4 damage to that creature's controller."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.If(
            Conditions.CardsInGraveyardAtLeast(7),
            Effects.DealDamage(4, creature) then Effects.DealDamage(4, EffectTarget.TargetController),
            Effects.DealDamage(4, creature),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "102"
        artist = "Don Hazeltine"
        imageUri = "https://cards.scryfall.io/normal/front/3/8/38c55518-7bdf-4a42-ae30-cd6525557a59.jpg?1783945148"
    }
}
