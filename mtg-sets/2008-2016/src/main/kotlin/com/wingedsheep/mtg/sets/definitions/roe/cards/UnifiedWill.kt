package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Unified Will — Rise of the Eldrazi #92
 * {1}{U} · Instant
 *
 * Counter target spell if you control more creatures than that spell's controller.
 *
 * The creature counts are compared as the spell resolves. "That spell's controller" resolves
 * through `Player.ControllerOf`, which reads a spell on the stack's caster.
 */
val UnifiedWill = card("Unified Will") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell if you control more creatures than that spell's controller."

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.If(
            condition = Conditions.CompareAmounts(
                DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).count(),
                ComparisonOperator.GT,
                DynamicAmounts.battlefield(Player.ControllerOf("target spell"), GameObjectFilter.Creature).count(),
            ),
            then = Effects.CounterSpell(),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "92"
        artist = "Matt Cavotta"
        flavorText = "\"We're glad to be of service—to be an audience to your failure.\"\n—Maizah Shere, Tazeem lullmage"
        imageUri = "https://cards.scryfall.io/normal/front/6/c/6cb50db7-f1d4-4f9d-ac60-564398af79ea.jpg?1783941990"
    }
}
