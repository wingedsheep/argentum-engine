package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Razormane Masticore
 * {5}
 * Artifact Creature — Masticore
 * 5/5
 * First strike
 * At the beginning of your upkeep, sacrifice this creature unless you discard a card.
 * At the beginning of your draw step, you may have this creature deal 3 damage to target creature.
 *
 * The Masticore upkeep (as on Molten-Tail Masticore) plus an optional targeted draw-step trigger.
 */
val RazormaneMasticore = card("Razormane Masticore") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Masticore"
    oracleText = "First strike (This creature deals combat damage before creatures without first strike.)\n" +
        "At the beginning of your upkeep, sacrifice this creature unless you discard a card.\n" +
        "At the beginning of your draw step, you may have this creature deal 3 damage to target creature."
    power = 5
    toughness = 5
    keywords(Keyword.FIRST_STRIKE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(cost = Costs.pay.Discard(), suffer = SacrificeSelfEffect)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.DRAW)
        optional = true
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(3, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "146"
        artist = "Jim Murray"
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b81dbdc0-dffe-4c10-9e81-d66a77eb6c49.jpg"
    }
}
