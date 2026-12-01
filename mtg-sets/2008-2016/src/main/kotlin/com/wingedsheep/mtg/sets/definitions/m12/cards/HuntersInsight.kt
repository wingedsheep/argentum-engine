package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Hunter's Insight — Magic 2012 #180
 * {2}{G} · Instant
 *
 * Choose target creature you control. Whenever that creature deals combat damage to a player or
 * planeswalker this turn, draw that many cards.
 *
 * The "whenever" clause is a delayed triggered ability the spell creates (CR 603.7), not an ability
 * granted to the creature — the Fire Giant's Fury shape. It watches the targeted creature, belongs
 * to the spell's caster (so *you* draw even if control of the creature changes), fires on every
 * qualifying damage event this turn (first strike plus regular damage, or a second combat), and
 * expires at end of turn. "That many" is the combat damage the trigger saw.
 */
val HuntersInsight = card("Hunter's Insight") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Choose target creature you control. Whenever that creature deals combat damage to a " +
        "player or planeswalker this turn, draw that many cards."

    spell {
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.CreateDelayedTrigger(
            effect = Effects.DrawCards(DynamicAmounts.triggerDamageAmount()),
            trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayerOrPlaneswalker),
            watchedTarget = creature,
            expiry = DelayedTriggerExpiry.EndOfTurn
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "180"
        artist = "Terese Nielsen"
        flavorText = "\"The predator knows the true way of the world. Life is conflict. Only the strong " +
            "survive.\"\n—Garruk Wildspeaker"
        imageUri = "https://cards.scryfall.io/normal/front/e/4/e4044a9f-43bd-4c32-9d53-29a27ad9be80.jpg?1783941059"
    }
}
