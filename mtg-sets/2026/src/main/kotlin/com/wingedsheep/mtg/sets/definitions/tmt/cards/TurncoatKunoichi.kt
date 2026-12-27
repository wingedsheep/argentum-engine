package com.wingedsheep.mtg.sets.definitions.tmt.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.sneak
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.SneakCostWasPaid
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Turncoat Kunoichi
 * {2}{W}
 * Creature — Mutant Ninja Fox
 * 3/2
 *
 * Sneak {2}{W}{B} (You may cast this spell for {2}{W}{B} if you also return an
 * unblocked attacker you control to hand during the declare blockers step. It
 * enters tapped and attacking.)
 * When this creature enters, choose target creature an opponent controls. Exile
 * that creature until this creature leaves the battlefield. If this creature's
 * sneak cost was paid, instead exile the chosen creature.
 */
val TurncoatKunoichi = card("Turncoat Kunoichi") {
    manaCost = "{2}{W}"
    colorIdentity = "WB"
    typeLine = "Creature — Mutant Ninja Fox"
    oracleText = "Sneak {2}{W}{B} (You may cast this spell for {2}{W}{B} if you also return an unblocked attacker you control to hand during the declare blockers step. It enters tapped and attacking.)\nWhen this creature enters, choose target creature an opponent controls. Exile that creature until this creature leaves the battlefield. If this creature's sneak cost was paid, instead exile the chosen creature."
    power = 3
    toughness = 2

    sneak("{2}{W}{B}")

    // ETB: exile the chosen creature. With the sneak cost paid the exile is permanent;
    // otherwise it returns when Turncoat Kunoichi leaves.
    triggeredAbility {
        trigger = Triggers.self.enters()
        val creature = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.If(
            condition = SneakCostWasPaid,
            then = Effects.Exile(creature),
            otherwise = Effects.MoveUntilSourceLeaves(creature, Zone.EXILE)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26"
        artist = "Manuel Castañón"
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3ae61336-a4ee-40cd-9a18-392d96b873a4.jpg?1769685362"
    }
}
