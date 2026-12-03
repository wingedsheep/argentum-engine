package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Burn the Impure
 * {1}{R}
 * Instant
 * Burn the Impure deals 3 damage to target creature. If that creature has infect,
 * Burn the Impure deals 3 damage to that creature's controller.
 *
 * Infect is checked on resolution against the creature's current (projected) keywords —
 * it isn't a targeting restriction. State-based actions aren't checked mid-resolution, so
 * the creature is still on the battlefield (with its controller) when the check runs.
 */
val BurnTheImpure = card("Burn the Impure") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Burn the Impure deals 3 damage to target creature. If that creature has infect, " +
        "Burn the Impure deals 3 damage to that creature's controller."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.DealDamage(3, creature) then
            Effects.If(
                condition = Conditions.TargetMatchesFilter(
                    GameObjectFilter.Creature.withKeyword(Keyword.INFECT),
                    creature,
                ),
                then = Effects.DealDamage(3, EffectTarget.TargetController),
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "59"
        artist = "Nic Klein"
        flavorText = "Flame doesn't kneel to Phyrexia."
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b5641730-428d-4484-866e-ec1ac669537f.jpg?1783941380"
        ruling(
            "2011-06-01",
            "If the creature is an illegal target when Burn the Impure resolves, the spell won't resolve and none of its effects will happen, even if that creature has infect."
        )
    }
}
