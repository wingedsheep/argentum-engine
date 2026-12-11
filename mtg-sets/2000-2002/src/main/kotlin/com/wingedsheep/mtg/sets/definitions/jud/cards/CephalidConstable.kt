package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Cephalid Constable
 * {1}{U}{U}
 * Creature — Octopus Wizard
 * 1/1
 *
 * Whenever this creature deals combat damage to a player, return up to that many target permanents
 * that player controls to their owner's hand.
 *
 * Same shape as Froghemoth: the combat-damage amount caps an "up to X" target requirement, and the
 * targets are restricted to permanents the damaged player controls.
 */
val CephalidConstable = card("Cephalid Constable") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Octopus Wizard"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature deals combat damage to a player, return up to that many target " +
        "permanents that player controls to their owner's hand."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        targets(
            TargetFilter.Permanent.controlledByTriggeringPlayer(),
            optional = true,
            dynamicMaxCount = DynamicAmounts.triggerDamageAmount(),
        )
        effect = Effects.ForEachTarget(Effects.ReturnToHand(EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "Alan Pollack"
        flavorText = "Cephalids don't police people. They police loyalties."
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6d98f05b-ddfe-4b93-b247-dbd1a89e0731.jpg?1783945130"
    }
}
