package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantCantLoseGameFromLife
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/**
 * Transcendence — Torment #20
 * {3}{W}{W}{W} · Enchantment
 *
 * You don't lose the game for having 0 or less life.
 * When you have 20 or more life, you lose the game.
 * Whenever you lose life, you gain 2 life for each 1 life you lost.
 *
 * The second ability is a state trigger (CR 603.8): it doesn't check again on resolution, so going
 * back below 20 life in response doesn't help.
 */
val Transcendence = card("Transcendence") {
    manaCost = "{3}{W}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "You don't lose the game for having 0 or less life.\n" +
        "When you have 20 or more life, you lose the game.\n" +
        "Whenever you lose life, you gain 2 life for each 1 life you lost. (Damage dealt to you causes you to lose life.)"

    staticAbility { ability = GrantCantLoseGameFromLife }

    stateTriggeredAbility {
        condition = Conditions.LifeAtLeast(20)
        effect = Effects.LoseGame()
        description = "When you have 20 or more life, you lose the game."
    }

    triggeredAbility {
        trigger = Triggers.you.losesLife()
        effect = Effects.GainLife(DynamicAmount.Multiply(DynamicAmounts.triggerLifeLost(), 2))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Rebecca Guay"
        imageUri = "https://cards.scryfall.io/normal/front/8/4/84e8bee2-9e3d-493c-a937-645bf3dcf0db.jpg?1783945166"
        ruling("2004-10-04", "If your life total is 20 or more and you control an effect that states “you can’t lose the game”, then an infinite loop is formed. If neither player wants to end the loop by removing one of these two cards from the battlefield, the game ends in a draw.")
    }
}
