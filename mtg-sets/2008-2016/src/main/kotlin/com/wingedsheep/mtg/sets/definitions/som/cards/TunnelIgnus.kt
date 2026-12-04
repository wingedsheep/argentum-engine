package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Tunnel Ignus — Scars of Mirrodin #105
 * {1}{R} · Creature — Elemental · 2/1
 *
 * Whenever a land enters under an opponent's control, if that player had another land enter the
 * battlefield under their control this turn, this creature deals 3 damage to that player.
 *
 * "Another land" is read off the per-player lands-entered log (the Groundswell/Bioengineered
 * Future tracker), which already holds the triggering land when the trigger is checked — so the
 * intervening-if is "two or more lands entered under that player's control this turn". The log is
 * a past-event record: earlier lands needn't still be on the battlefield, theirs, or lands, and
 * lands entering simultaneously each see the others (both 2011-01-01 rulings). "That player" is
 * the triggering land's controller ([Player.ControllerOfTriggeringEntity] / its last-known
 * controller for the damage), as on Zo-Zu the Punisher.
 */
val TunnelIgnus = card("Tunnel Ignus") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    power = 2
    toughness = 1
    oracleText = "Whenever a land enters under an opponent's control, if that player had another land " +
        "enter the battlefield under their control this turn, this creature deals 3 damage to that player."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.opponentControls()).enters()
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.landsEnteredUnderControlThisTurn(Player.ControllerOfTriggeringEntity),
            ComparisonOperator.GTE,
            2,
        )
        effect = Effects.DealDamage(3, EffectTarget.ControllerOfTriggeringEntity)
        description = "Whenever a land enters under an opponent's control, if that player had another " +
            "land enter the battlefield under their control this turn, this creature deals 3 damage " +
            "to that player."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "105"
        artist = "Scott Chou"
        flavorText = "Fight mischief with mischief."
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c3016e6b-32b2-4fa7-91c0-ec8fbe345760.jpg?1783941721"
        ruling("2011-01-01", "Whenever a land an opponent controls enters, this ability triggers only if another land had already entered the battlefield under that opponent's control this turn. It doesn't matter if that other land is still on the battlefield, is still under that player's control, or is still a land.")
        ruling("2011-01-01", "If multiple lands an opponent controls enter at the same time, Tunnel Ignus's ability triggers that many times, even if no other lands had entered the battlefield under that player's control earlier in the turn. That's because each ability takes into consideration the other land(s) that entered at the same time as the one that caused it to trigger.")
    }
}
