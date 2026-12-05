package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient

/**
 * Rapacious One — Rise of the Eldrazi #162
 * {5}{R} · Creature — Eldrazi Drone · 5/4
 *
 * Trample
 * Whenever this creature deals combat damage to a player, create that many 0/1 colorless Eldrazi
 * Spawn creature tokens. They have "Sacrifice this token: Add {C}."
 */
val RapaciousOne = card("Rapacious One") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Eldrazi Drone"
    power = 5
    toughness = 4
    oracleText = "Trample\n" +
        "Whenever this creature deals combat damage to a player, create that many 0/1 colorless Eldrazi " +
        "Spawn creature tokens. They have \"Sacrifice this token: Add {C}.\""

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.CreateEldraziSpawn(DynamicAmounts.triggerDamageAmount())
        description = "Whenever this creature deals combat damage to a player, create that many 0/1 colorless " +
            "Eldrazi Spawn creature tokens. They have \"Sacrifice this token: Add {C}.\""
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "162"
        artist = "Jason A. Engle"
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e3befaa0-55a3-4e34-8051-1ab19eabd7d2.jpg?1783941971"
    }
}
