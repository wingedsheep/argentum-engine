package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Dark Temper
 * {2}{R}
 * Instant
 * Dark Temper deals 2 damage to target creature. If you control a black permanent, destroy the
 * creature instead.
 *
 * A self-replacement either-or (Kellan's Lightblades' shape): [Effects.If] checks
 * [Conditions.YouControl] over a black permanent as the spell resolves, and when it holds the
 * spell destroys the creature without dealing any damage at all.
 */
val DarkTemper = card("Dark Temper") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Dark Temper deals 2 damage to target creature. If you control a black permanent, " +
        "destroy the creature instead."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.If(
            condition = Conditions.YouControl(GameObjectFilter.Permanent.withColor(Color.BLACK)),
            then = Effects.Destroy(creature),
            otherwise = Effects.DealDamage(2, creature),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "61"
        artist = "Jaime Jones"
        flavorText = "When you've got the temperament of a dragon, every argument is one you'll win."
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e3209997-8cdc-40e9-9e95-92a0f33e7f8e.jpg?1783942480"
        ruling("2009-02-01", "This checks the colors of permanents you control as it resolves.")
        ruling(
            "2009-02-01",
            "Dark Temper has a self-replacement effect, which applies before other prevention or " +
                "replacement effects would. If you control a black permanent as Dark Temper resolves, " +
                "it doesn't deal damage at all (so damage prevention or redirection effects would have " +
                "no effect); it simply destroys the targeted creature.",
        )
    }
}
