package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.AnyTarget
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetChooser

/**
 * Pandemonium — Exodus #93
 * {3}{R} · Enchantment
 *
 * Whenever a creature enters, that creature's controller may have it deal damage equal to its power to
 * any target of their choice.
 *
 * Pandemonium's controller controls the triggered ability, but the entering creature's controller
 * makes both choices (2006-09-25 ruling): the target as the ability goes on the stack
 * ([TargetChooser.ControllerOfTriggeringEntity]) and whether to deal the damage as it resolves (the
 * `decisionMaker`). The creature is the source of the damage, and its power is read on resolution,
 * from last-known information if it has left.
 */
val Pandemonium = card("Pandemonium") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature enters, that creature's controller may have it deal damage equal to its " +
        "power to any target of their choice."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).enters()
        val any = target(AnyTarget(chooser = TargetChooser.ControllerOfTriggeringEntity))
        effect = Effects.May(
            Effects.DealDamage(
                amount = DynamicAmounts.triggeringPower(),
                target = any,
                damageSource = EffectTarget.TriggeringEntity,
            ),
            prompt = "Have the creature that entered deal damage equal to its power to the chosen target?",
            decisionMaker = EffectTarget.ControllerOfTriggeringEntity,
        )
        description = "Whenever a creature enters, that creature's controller may have it deal damage equal to " +
            "its power to any target of their choice."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "93"
        artist = "Pete Venters"
        flavorText = "\"If we cannot live proudly, we die so!\"\n" +
            "—Eladamri, Lord of Leaves"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5f618231-28bb-4cdd-b887-a8aa186814d5.jpg?1783946510"
        ruling(
            "2006-09-25",
            "If player A controls Pandemonium when a creature enters under player B's control, player A " +
                "controls the triggered ability even though player B chooses the target and chooses whether to " +
                "have the creature deal damage, which could be important if multiple abilities controlled by " +
                "multiple players trigger."
        )
        ruling(
            "2004-10-04",
            "The triggered ability does not check the creature's power until the ability resolves. If the " +
                "creature is not on the battlefield when the ability resolves, it does damage equal to the power " +
                "of the creature right before it left the battlefield. This means that if a creature enters " +
                "which can destroy itself as an \"enters\" ability, the order of resolution of the triggered " +
                "abilities does not matter."
        )
    }
}
