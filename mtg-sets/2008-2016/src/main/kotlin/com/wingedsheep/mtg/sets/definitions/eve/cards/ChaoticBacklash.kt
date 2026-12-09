package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Chaotic Backlash
 * {4}{R}
 * Instant
 * Chaotic Backlash deals damage to target player equal to twice the number of white and/or blue
 * permanents they control.
 *
 * The count is taken at resolution over the targeted player's permanents that are white, blue, or
 * both (`withAnyColor`, read off projected colours), so a white-blue permanent counts once.
 */
val ChaoticBacklash = card("Chaotic Backlash") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Chaotic Backlash deals damage to target player equal to twice the number of white " +
        "and/or blue permanents they control."

    spell {
        val player = target(Targets.Player)
        effect = Effects.DealDamage(
            DynamicAmounts.battlefield(
                Player.TargetPlayer,
                GameObjectFilter.Permanent.withAnyColor(Color.WHITE, Color.BLUE)
            ).count() * 2,
            player
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "49"
        artist = "Carl Frank"
        flavorText = "The concept of thoughtweft fascinates the Nighthearth cult. Imagine, bringing " +
            "agony to an entire people by torturing just one."
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c1f96c71-e585-4c99-b054-e53ab12b392c.jpg?1783942684"
        ruling(
            "2008-08-01",
            "Each permanent is counted only once. For example, if the targeted player controls a white " +
                "creature, a blue enchantment, and a white-blue creature, Chaotic Backlash will deal 6 " +
                "damage to that player."
        )
    }
}
