package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Sunken Hope — Planeshift #37
 * {3}{U}{U}
 * Enchantment
 * At the beginning of each player's upkeep, that player returns a creature they control to its
 * owner's hand.
 *
 * The return is the upkeep player's choice on resolution, not a target. The zone transition routes
 * the card to its owner's hand.
 */
val SunkenHope = card("Sunken Hope") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each player's upkeep, that player returns a creature they control to its owner's hand."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val creatures = gather(
                CardSource.BattlefieldMatching(
                    filter = GameObjectFilter.Creature,
                    player = Player.TriggeringPlayer,
                )
            )
            val returned = chooseExactly(
                1,
                from = creatures,
                chooser = Chooser.TriggeringPlayer,
                prompt = "Return a creature you control to its owner's hand",
                useTargetingUI = true
            )
            toHand(returned, Player.TriggeringPlayer)
        }
        description = "At the beginning of each player's upkeep, that player returns a creature they control to its owner's hand."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Greg Staples"
        flavorText = "While Dominarians fought for their world, Rath stole it from under their feet."
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5f12ac0c-cfe6-4f08-b6df-20be4ce83e8c.jpg?1783945623"
    }
}
