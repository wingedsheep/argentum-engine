package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Ashling, the Extinguisher — Eventide #33
 * {2}{B}{B} · Legendary Creature — Elemental Shaman · 4/4
 *
 * Whenever Ashling deals combat damage to a player, choose target creature that player controls.
 * The player sacrifices that creature.
 *
 * - "That player" is the damaged player — `controlledByTriggeringPlayer()`, as on Throat Slitter.
 *   The filter is re-checked on resolution, so a creature that changed control in between is an
 *   illegal target and nothing is sacrificed (2013-07-01 ruling: "if they still control it").
 * - The creature's controller (the damaged player) sacrifices it, so `sacrificedByItsController`;
 *   the default would only sacrifice a permanent Ashling's controller controls.
 */
val AshlingTheExtinguisher = card("Ashling, the Extinguisher") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Elemental Shaman"
    power = 4
    toughness = 4
    oracleText = "Whenever Ashling deals combat damage to a player, choose target creature that player " +
        "controls. The player sacrifices that creature."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        val t = target(TargetFilter.Creature.controlledByTriggeringPlayer())
        effect = Effects.SacrificeTarget(t, sacrificedByItsController = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "33"
        artist = "Wayne Reynolds"
        flavorText = "The Aurora had transformed her into a relentless force of destruction."
        imageUri = "https://cards.scryfall.io/normal/front/3/5/350580d8-45db-4428-a292-cc4802bf1e4d.jpg?1783942688"
        ruling(
            "2013-07-01",
            "The target of the ability is chosen when Ashling's ability is put on the stack. When the " +
                "ability resolves, the player dealt combat damage by Ashling sacrifices that creature if " +
                "they still control it. Neither regeneration nor indestructible can save a creature from " +
                "being sacrificed."
        )
    }
}
