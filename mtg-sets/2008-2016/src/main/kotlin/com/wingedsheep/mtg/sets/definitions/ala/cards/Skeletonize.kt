package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Skeletonize — Shards of Alara #114 (canonical printing; reprinted in Masters 25)
 * {4}{R} · Instant
 *
 * Skeletonize deals 3 damage to target creature. When a creature dealt damage this way dies this
 * turn, create a 1/1 black Skeleton creature token with "{B}: Regenerate this token."
 *
 * The damage, then — only if the spell's own damage record shows the target was actually dealt
 * damage (prevented damage leaves none, Falling Star's reading) — a delayed `Triggers.self.dies()`
 * scoped to that creature via `watchedTarget`, expiring at end of turn. The delayed trigger is the
 * caster's, so the caster gets the token whoever controlled the creature (2018-03-16 ruling).
 */
val Skeletonize = card("Skeletonize") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Skeletonize deals 3 damage to target creature. When a creature dealt damage this way dies " +
        "this turn, create a 1/1 black Skeleton creature token with \"{B}: Regenerate this token.\""

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.DealDamage(3, creature) then
            Effects.If(
                condition = Conditions.TargetMatchesFilter(
                    GameObjectFilter.Creature.wasDealtDamageBySourceThisTurn(),
                    creature,
                ),
                then = Effects.CreateDelayedTrigger(
                    effect = Effects.CreateToken(
                        power = 1,
                        toughness = 1,
                        colors = setOf(Color.BLACK),
                        creatureTypes = setOf("Skeleton"),
                        activatedAbilities = listOf(
                            grantedActivatedAbility {
                                cost = Costs.Mana("{B}")
                                effect = Effects.Regenerate(EffectTarget.Self)
                            }
                        ),
                        imageUri = "https://cards.scryfall.io/normal/front/6/8/6894192e-782b-49ef-b9fc-28b76e2268ab.jpg?1783942525",
                    ),
                    trigger = Triggers.self.dies(),
                    watchedTarget = creature,
                    expiry = DelayedTriggerExpiry.EndOfTurn,
                ),
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "114"
        artist = "Karl Kopinski"
        flavorText = "Fire burns away both flesh and freedom."
        imageUri = "https://cards.scryfall.io/normal/front/9/6/96c7f048-3e2b-4e97-a900-36da9b6ee2a8.jpg?1783942558"
        ruling("2018-03-16", "You get the token created by Skeletonize's delayed triggered ability regardless of who controlled the creature.")
    }
}
