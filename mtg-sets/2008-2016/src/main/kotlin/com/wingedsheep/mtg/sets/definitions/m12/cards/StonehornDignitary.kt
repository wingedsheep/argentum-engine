package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Stonehorn Dignitary
 * {3}{W}
 * Creature — Rhino Soldier
 * 1/4
 * When this creature enters, target opponent skips their next combat phase.
 *
 * One combat phase — the opponent's next one that would happen, natural or additional — not every
 * combat of their next turn (that is False Peace's `SkipCombatPhases`).
 */
val StonehornDignitary = card("Stonehorn Dignitary") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Rhino Soldier"
    oracleText = "When this creature enters, target opponent skips their next combat phase."
    power = 1
    toughness = 4

    triggeredAbility {
        trigger = Triggers.self.enters()
        val opponent = target(Targets.Opponent)
        effect = Effects.SkipNextStepOrPhase(TurnPart.COMBAT_PHASE, opponent)
        description = "When this creature enters, target opponent skips their next combat phase."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "37"
        artist = "Dave Kendall"
        flavorText = "It did not escape the ambassador's notice that the sound of war drums could also marshal the city to attention."
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c3797f7f-489d-4735-af56-6359e0fa0a6b.jpg?1783941097"
    }
}
