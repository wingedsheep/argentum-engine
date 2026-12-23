package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerStopCost
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Glass Asp — Time Spiral #197
 * {1}{G}{G}
 * Creature — Snake
 * 2/1
 * Whenever this creature deals combat damage to a player, that player loses 2 life at the beginning
 * of their next draw step unless they pay {2} before that step.
 */
val GlassAsp = card("Glass Asp") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Snake"
    power = 2
    toughness = 1
    oracleText = "Whenever this creature deals combat damage to a player, that player loses 2 life at the " +
        "beginning of their next draw step unless they pay {2} before that step."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        val player = EffectTarget.PlayerRef(Player.TriggeringPlayer)
        effect = Effects.CreateDelayedTrigger(
            step = Step.DRAW,
            fireOnPlayer = player,
            effect = Effects.LoseLife(2, player),
            stopCost = DelayedTriggerStopCost(ManaCost.parse("{2}"), payer = player)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "197"
        artist = "Richard Kane Ferguson"
        flavorText = "Its venom induces a fever that causes its victims to relive the attack in recurring, " +
            "haunting visions."
        imageUri = "https://cards.scryfall.io/normal/front/1/1/118253e9-f33a-455d-b785-dd9df657e7cf.jpg?1783943212"
        ruling(
            "2006-09-25",
            "After Glass Asp's triggered ability resolves, the affected player has the ability to perform a " +
                "special action of paying {2}. This action may be performed any time the player has priority, " +
                "and it doesn't use the stack. It may be performed only once. Once that player's next draw step " +
                "begins, the player no longer has the ability to perform this action. If the player performed " +
                "the action, the delayed \"lose 2 life\" triggered ability won't trigger. Otherwise, it will."
        )
    }
}
