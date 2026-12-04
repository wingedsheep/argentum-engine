package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetChooser
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Necrotic Plague — Magic 2011 #107 (canonical printing; its only printing)
 * {2}{B}{B} · Enchantment — Aura
 *
 * Enchant creature
 * Enchanted creature has "At the beginning of your upkeep, sacrifice this creature."
 * When enchanted creature dies, its controller chooses target creature one of their opponents
 * controls. Return this card from its owner's graveyard to the battlefield attached to that creature.
 *
 * - The upkeep sacrifice is *granted* to the creature ([GrantTriggeredAbility] over
 *   [GroupFilter.attachedCreature], the Instill Furor shape), so "your upkeep" is the creature's
 *   controller's and "this creature" ([EffectTarget.Self]) is the creature itself (ruling).
 * - The dies trigger belongs to the Aura's controller, but the dead creature's last-known controller
 *   picks the target ([TargetChooser.TriggeringPlayer]: a zone-change trigger's triggering player is
 *   the object's last-known controller). "One of their opponents" is relative to that chooser, so the
 *   filter excludes the triggering player's creatures rather than reading `opponentControls()`, which
 *   is relative to the Aura's controller.
 * - The Aura comes back under the trigger controller's control (ruling), not the host's —
 *   `controllerOverride = EffectTarget.Controller`.
 * - "From its owner's graveyard": it returns only if it is still there as the ability resolves. With
 *   no legal target the mandatory trigger is removed from the stack, and an illegal target at
 *   resolution fizzles it, leaving the card in the graveyard either way (rulings).
 */
val NecroticPlague = card("Necrotic Plague") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature has \"At the beginning of your upkeep, sacrifice this creature.\"\n" +
        "When enchanted creature dies, its controller chooses target creature one of their opponents " +
        "controls. Return this card from its owner's graveyard to the battlefield attached to that creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.you.beginningOf(Step.UPKEEP),
                effect = Effects.SacrificeTarget(EffectTarget.Self),
                descriptionOverride = "At the beginning of your upkeep, sacrifice this creature.",
            ),
            filter = GroupFilter.attachedCreature(),
        )
    }

    triggeredAbility {
        trigger = Triggers.attached.dies()
        val host = target(
            TargetFilter(
                GameObjectFilter.Creature.withControllerPredicate(
                    ControllerPredicate.Not(ControllerPredicate.ControlledByTriggeringPlayer)
                )
            ),
            chooser = TargetChooser.TriggeringPlayer,
        )
        effect = Effects.If(
            Conditions.SourceInZone(Zone.GRAVEYARD),
            Effects.ReturnSelfToBattlefieldAttached(
                target = host,
                controllerOverride = EffectTarget.Controller,
            )
        )
        description = "When enchanted creature dies, its controller chooses target creature one of " +
            "their opponents controls. Return this card from its owner's graveyard to the battlefield " +
            "attached to that creature."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "107"
        artist = "Jaime Jones"
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2e7573a8-be2b-46a5-8862-db0980968088.jpg?1783941813"
        ruling(
            "2010-08-15",
            "Necrotic Plague grants the sacrifice ability to the creature it's enchanting. That means it " +
                "triggers at the beginning of the upkeep of the creature's controller (not necessarily " +
                "Necrotic Plague's controller)."
        )
        ruling(
            "2010-08-15",
            "The player that controls Necrotic Plague at the time the enchanted creature is put into a " +
                "graveyard is the player who controls the last ability (even though that creature's " +
                "controller is the one who chooses its target). The first player returns Necrotic Plague " +
                "to the battlefield under their control, regardless of whose graveyard it was put into. " +
                "Note that the ability is mandatory; a target must be chosen if able, and Necrotic Plague " +
                "must be returned to the battlefield if able."
        )
        ruling(
            "2010-08-15",
            "If no legal target can be chosen for Necrotic Plague's last ability, it just remains in its " +
                "owner's graveyard. Similarly, if the targeted creature becomes an illegal target by the " +
                "time the ability resolves, the ability doesn't resolve and Necrotic Plague remains in its " +
                "owner's graveyard."
        )
    }
}
