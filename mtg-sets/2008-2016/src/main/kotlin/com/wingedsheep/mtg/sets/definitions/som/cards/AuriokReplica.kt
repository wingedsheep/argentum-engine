package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter

/**
 * Auriok Replica
 * {3}
 * Artifact Creature — Cleric
 * 2/2
 *
 * {W}, Sacrifice this creature: Prevent all damage a source of your choice would deal to you this turn.
 *
 * The source is chosen on resolution, untargeted ([PreventionSourceFilter.Chosen]); only the damage
 * to you is shielded (Consulate Surveillance shape).
 */
val AuriokReplica = card("Auriok Replica") {
    manaCost = "{3}"
    colorIdentity = "W"
    typeLine = "Artifact Creature — Cleric"
    power = 2
    toughness = 2
    oracleText = "{W}, Sacrifice this creature: Prevent all damage a source of your choice would deal to you this turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.SacrificeSelf)
        effect = Effects.PreventDamage(sources = PreventionSourceFilter.Chosen())
        description = "{W}, Sacrifice this creature: Prevent all damage a source of your choice would deal to you this turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "138"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "All the loyalty of the Auriok with only a trace of their self-righteousness."
        imageUri = "https://cards.scryfall.io/normal/front/0/2/02745a0a-9872-4c30-a25d-61695c5fa9cc.jpg?1783941714"
        ruling(
            "2011-01-01",
            "You choose a source of damage as the ability resolves. Since the ability doesn't target " +
                "the source, you could choose a source with protection from artifacts, for example."
        )
        ruling(
            "2011-01-01",
            "If the chosen source would deal damage to you and to other creatures, players, and/or " +
                "planeswalkers, only the damage that would be dealt to you is prevented."
        )
    }
}
