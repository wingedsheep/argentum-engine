package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Sudden Impact — Tempest #208 (canonical printing)
 * {3}{R} · Instant
 *
 * Sudden Impact deals damage to target player equal to the number of cards in that player's hand.
 *
 * The targeted player's hand is counted on resolution.
 */
val SuddenImpact = card("Sudden Impact") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Sudden Impact deals damage to target player equal to the number of cards in that player's hand."

    spell {
        val player = target(Targets.Player)
        effect = Effects.DealDamage(DynamicAmounts.count(Player.TargetPlayer, Zone.HAND), player)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "208"
        artist = "Alan Pollack"
        flavorText = "The *Predator* roared like an unruly beast, and the *Weatherlight* suddenly listed. \"No!\" screamed Hanna."
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1d7fd516-4b0d-407f-b0c2-d656ad160b8d.jpg?1783946623"
    }
}
