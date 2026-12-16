package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Barren Glory
 * {4}{W}{W}
 * Enchantment
 * At the beginning of your upkeep, if you control no permanents other than this enchantment and
 * have no cards in hand, you win the game.
 *
 * Both halves are one intervening "if", checked as the upkeep begins and again on resolution;
 * `excludeSelf` leaves Barren Glory itself out of the "no permanents" search.
 */
val BarrenGlory = card("Barren Glory") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, if you control no permanents other than this enchantment " +
        "and have no cards in hand, you win the game."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.All(
            Conditions.YouControl(GameObjectFilter.Permanent, negate = true, excludeSelf = true),
            Conditions.EmptyHand
        )
        effect = Effects.WinGame()
        description = "At the beginning of your upkeep, if you control no permanents other than this " +
            "enchantment and have no cards in hand, you win the game."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "3"
        artist = "Dave Kendall"
        flavorText = "\"The only perfect world is an empty world, with no one to sin or wage war.\"\n—Tarran, magus of the disk"
        imageUri = "https://cards.scryfall.io/normal/front/1/2/12220d53-3356-4541-aa43-a0de6ed3f7d0.jpg?1783943130"
        ruling("2007-05-01", "Both conditions need to be true for Barren Glory's ability to trigger, and they both need to be true when the ability resolves or it will do nothing. In between, you can control permanents and/or have cards in hand.")
    }
}
