package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Cryptoplasm — Mirrodin Besieged #23 (canonical printing)
 * {1}{U}{U} · Creature — Shapeshifter · 2/2
 *
 * At the beginning of your upkeep, you may have this creature become a copy of another target
 * creature, except it has this ability.
 *
 * Vesuvan Doppelganger's upkeep trigger, printed rather than granted: the target is chosen when
 * the trigger goes on the stack and the "may" is decided on resolution (2011-06-01 rulings).
 * `retainResolvingTriggeredAbility` is "except it has this ability"; the copy is indefinite
 * (`Duration.Permanent` by default) until a later copy overwrites it.
 */
val Cryptoplasm = card("Cryptoplasm") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Shapeshifter"
    power = 2
    toughness = 2
    oracleText = "At the beginning of your upkeep, you may have this creature become a copy of " +
        "another target creature, except it has this ability."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val creature = target(TargetFilter.OtherCreature)
        description = "At the beginning of your upkeep, you may have this creature become a copy of " +
            "another target creature, except it has this ability."
        effect = Effects.May(
            Effects.EachPermanentBecomesCopyOfTarget(
                target = creature,
                affected = EffectTarget.Self,
                exceptions = CopyExceptions(retainResolvingTriggeredAbility = true),
            ),
            sourceRequiredZone = Zone.BATTLEFIELD,
            descriptionOverride = "Have this creature become a copy of that creature?",
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Eric Deschamps"
        flavorText = "\"If left in the enemy's shape too long, it might be lost to them.\"\n—Vy Covalt, Neurok agent"
        imageUri = "https://cards.scryfall.io/normal/front/1/5/15a31710-c1d6-45e4-9dbe-a75453a74da0.jpg?1783941388"
        ruling(
            "2011-06-01",
            "You choose the target for the triggered ability when the ability is put onto the stack. " +
                "You choose whether or not Cryptoplasm becomes a copy of that creature when the ability resolves."
        )
        ruling(
            "2011-06-01",
            "The copy effect lasts indefinitely. Often, it will last until it is overwritten by another " +
                "copy effect (if it copies another creature on a future turn, perhaps.)"
        )
        ruling(
            "2011-06-01",
            "If another creature becomes a copy of Cryptoplasm, it will become a copy of whatever " +
                "Cryptoplasm is currently copying (if anything), plus it will have Cryptoplasm's triggered ability."
        )
    }
}
