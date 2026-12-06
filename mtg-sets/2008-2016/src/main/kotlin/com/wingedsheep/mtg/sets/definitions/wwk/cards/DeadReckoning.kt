package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Dead Reckoning — Worldwake #56
 * {1}{B}{B} · Sorcery · Common
 *
 * You may put target creature card from your graveyard on top of your library. If you do, Dead
 * Reckoning deals damage equal to that card's power to target creature.
 *
 * Both targets are chosen at cast. On resolution the caster decides whether to move the card;
 * the damage is gated on the move actually happening (declined, or the graveyard card no longer
 * a legal target, means no damage) — a tracked move, so "if you do" reads whether the card moved. The card's power is read in the library, i.e. its printed power.
 */
val DeadReckoning = card("Dead Reckoning") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "You may put target creature card from your graveyard on top of your library. If you do, " +
        "Dead Reckoning deals damage equal to that card's power to target creature."

    spell {
        val creatureCardInYourGraveyard = target(TargetFilter.CreatureInYourGraveyard)
        val creature = target(TargetFilter.Creature)
        effect = Effects.May(
            Effects.IfYouDo(
                action = Effects.Pipeline {
                    val card = gather(CardSource.Entity(creatureCardInYourGraveyard))
                    moveTracked(card, CardDestination.ToZone(Zone.LIBRARY, placement = ZonePlacement.Top), name = "tucked")
                },
                then = Effects.DealDamage(
                    DynamicAmounts.powerOf(creatureCardInYourGraveyard),
                    creature,
                    damageSource = EffectTarget.Self
                ),
                successCriterion = SuccessCriterion.CollectionNonEmpty("tucked")
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "56"
        artist = "Svetlin Velinov"
        flavorText = "Many venture out to hunt for treasures. Others lie in wait to hunt the hunters."
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ad16a3b8-e99e-47ed-92ce-ef42310f9f46.jpg?1783942056"
    }
}
