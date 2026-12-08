package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Vicious Shadows — Shards of Alara #119
 * {6}{R} · Enchantment
 *
 * Whenever a creature dies, you may have this enchantment deal damage to target player equal to
 * the number of cards in that player's hand.
 *
 * Fires on any creature dying, either side (Black Market / Soul Net shape). The amount counts the
 * chosen target's own hand via its bound handle (`player.asPlayer`, Search Warrant shape), read
 * when the trigger resolves; the "you may" is an optional resolution-time yes/no.
 */
val ViciousShadows = card("Vicious Shadows") {
    manaCost = "{6}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature dies, you may have this enchantment deal damage to target player " +
        "equal to the number of cards in that player's hand."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).dies()
        optional = true
        val player = target(Targets.Player)
        effect = Effects.DealDamage(DynamicAmounts.count(player.asPlayer, Zone.HAND), player)
        description = "Whenever a creature dies, you may have this enchantment deal damage to target " +
            "player equal to the number of cards in that player's hand."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "119"
        artist = "Joshua Hagler"
        flavorText = "\"Thrashes of the ancient past still linger in spirit and shadow, desperate to sink " +
            "their claws into our souls.\"\n—Rakka Mar"
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d040791e-eee4-4eef-ace1-507216a5d268.jpg?1783942556"
        ruling("2008-10-01", "The player you target doesn't have to be the controller of the creature that was put into a graveyard.")
        ruling("2008-10-01", "The number of cards in the targeted opponent's hand is checked only when the ability resolves.")
    }
}
